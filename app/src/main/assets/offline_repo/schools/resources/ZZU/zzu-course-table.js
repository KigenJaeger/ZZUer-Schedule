(async function () {
  const COURSE_PAGE_PATH = '/student/for-std/course-table';
  const clean = (value) => String(value || '').replace(/\s+/g, ' ').trim();

  function expandWeeks(value) {
    const weeks = new Set();
    (value.match(/\d+(?:\s*[~-]\s*\d+)?/g) || []).forEach((part) => {
      const [start, end = start] = part.split(/[~-]/).map((number) => Number(number.trim()));
      for (let week = start; week <= end; week += 1) weeks.add(week);
    });
    return [...weeks].filter((week) => week > 0 && week <= 30).sort((a, b) => a - b);
  }

  function frameDocuments() {
    const documents = [document];
    for (let index = 0; index < window.frames.length; index += 1) {
      try { documents.push(window.frames[index].document); } catch (_) { /* inaccessible frame */ }
    }
    return documents;
  }

  function findCourseDocument() {
    return frameDocuments().find((doc) => {
      const url = doc.location?.pathname || '';
      return url.includes(COURSE_PAGE_PATH) || doc.querySelectorAll('.course-name').length > 0;
    });
  }

  const scheduleRulePattern = /\([^()]*?\d[^()]*?周\)\s*\(\d+\s*[-~]\s*\d+节\)/;
  const zzuTimeSlots = [
    { number: 1, startTime: '08:00', endTime: '08:45' },
    { number: 2, startTime: '08:55', endTime: '09:40' },
    { number: 3, startTime: '10:10', endTime: '10:55' },
    { number: 4, startTime: '11:05', endTime: '11:50' },
    { number: 5, startTime: '14:00', endTime: '14:45' },
    { number: 6, startTime: '14:55', endTime: '15:40' },
    { number: 7, startTime: '16:00', endTime: '16:45' },
    { number: 8, startTime: '16:55', endTime: '17:40' },
    { number: 9, startTime: '19:00', endTime: '19:45' },
    { number: 10, startTime: '19:55', endTime: '20:40' }
  ];

  function courseBlock(nameNode) {
    let node = nameNode.parentElement;
    for (let level = 0; node && level < 8; level += 1) {
      const text = clean(node.innerText);
      if (node.querySelectorAll('.course-name').length === 1 &&
          scheduleRulePattern.test(text)) return node;
      node = node.parentElement;
    }
    return null;
  }

  function courseText(nameNode) {
    const block = courseBlock(nameNode);
    if (block) return clean(block.innerText);

    // 郑大页面在一个格子中存在多门课时，课程卡片没有稳定的外层容器。
    // 只能按 .course-name 在该格子中的顺序切分，绝不能回退为整个 <td>，
    // 否则会把相邻课程的周次和节次错误地归入当前课程。
    const cell = nameNode.closest('td, th');
    if (!cell) return '';

    const names = [...cell.querySelectorAll('.course-name')];
    const nameIndex = names.indexOf(nameNode);
    const text = clean(cell.innerText);
    if (nameIndex < 0 || !text) return '';

    let searchFrom = 0;
    const offsets = [];
    for (const node of names) {
      const nodeName = clean(node.textContent);
      const offset = nodeName ? text.indexOf(nodeName, searchFrom) : -1;
      if (offset < 0) return '';
      offsets.push(offset);
      searchFrom = offset + nodeName.length;
    }

    return text.slice(offsets[nameIndex], offsets[nameIndex + 1]).trim();
  }

  async function findCourseTable() {
    for (let attempt = 0; attempt < 20; attempt += 1) {
      const doc = findCourseDocument();
      const table = doc && [...doc.querySelectorAll('table')]
        .find((candidate) => candidate.querySelectorAll('.course-name').length > 0);
      if (doc && table) return { doc, table };
      await new Promise((resolve) => setTimeout(resolve, 500));
    }
    return null;
  }

  function parseCourse(nameNode, day) {
    const name = clean(nameNode.textContent);
    const raw = courseText(nameNode);
    if (!name || !raw) return [];
    const rules = [...raw.matchAll(/\(([^()]*?\d[^()]*?周)\)\s*\((\d+)\s*[-~]\s*(\d+)节\)\s*([^()]*?)(?=\s*\([^()]*?\d[^()]*?周\)|\s*班级:|$)/g)];
    const seen = new Set();
    return rules.map((match) => {
      const weeks = expandWeeks(match[1]);
      const startSection = Number(match[2]);
      const endSection = Number(match[3]);
      const detail = clean(match[4]).split(/\s*(?:&|人数[:：])/)[0];
      const tokens = detail.split(' ');
      const teacher = tokens.pop() || '';
      const position = tokens.join(' ');
      return { name, teacher, position, day, startSection, endSection, weeks, remark: raw };
    }).filter((course) => {
      if (!course.weeks.length || !course.startSection || !course.endSection || course.startSection > course.endSection) return false;
      const key = [course.name, course.day, course.startSection, course.endSection, course.weeks.join(','), course.position, course.teacher].join('|');
      if (seen.has(key)) return false;
      seen.add(key);
      return true;
    });
  }

  const coursePage = await findCourseTable();
  if (!coursePage) {
    AndroidBridge.showToast('课表仍在加载，请稍候后重试。');
    return;
  }
  const { doc: courseDocument, table: mainTable } = coursePage;
  const courses = [];

  [...mainTable.querySelectorAll('tr')].forEach((row) => {
    const cells = [...row.querySelectorAll(':scope > th, :scope > td')];
    cells.slice(1, 8).forEach((cell, index) => {
      cell.querySelectorAll('.course-name').forEach((nameNode) => {
        courses.push(...parseCourse(nameNode, index + 1));
      });
    });
  });

  const uniqueCourses = [...new Map(courses.map((course) => [
    [course.name, course.day, course.startSection, course.endSection,
      course.weeks.join(','), course.position, course.teacher].join('|'),
    course
  ])).values()];
  if (!uniqueCourses.length) {
    AndroidBridge.showToast('没有识别到可导入课程，请确认已进入课表页面。');
    return;
  }

  const pageText = clean(courseDocument.body?.innerText);
  const semesterStartDate = pageText.match(/学期起始日期[:：]\s*(\d{4}-\d{2}-\d{2})/)?.[1] || null;
  try {
    await window.AndroidBridgePromise.saveImportedCourses(JSON.stringify(uniqueCourses));
    await window.AndroidBridgePromise.savePresetTimeSlots(JSON.stringify(zzuTimeSlots));
    // 即使页面没有显示学期起始日期，也要写入配置，让已有课表同步为七天视图。
    await window.AndroidBridgePromise.saveCourseConfig(JSON.stringify({ semesterStartDate }));
    AndroidBridge.showToast(`已导入 ${uniqueCourses.length} 条郑大课程安排`);
    AndroidBridge.notifyTaskCompletion();
  } catch (error) {
    AndroidBridge.showToast(`导入失败：${error.message || '未知错误'}`);
  }
})();
