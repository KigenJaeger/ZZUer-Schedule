package com.kigenjaeger.zzuer.schedule.ui.schoolselection.web

import android.webkit.WebView

const val DESKTOP_USER_AGENT = "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36"

/**
 * 注入网页端交互所需的所有业务 JavaScript 代码。
 */
fun WebView.injectAllJavaScript(isDesktopMode: Boolean) {
    evaluateJavascript("""
        window._androidPromiseResolvers = {};
        window._androidPromiseRejectors = {};

        window._resolveAndroidPromise = function(promiseId, result) {
            if (window._androidPromiseResolvers[promiseId]) {
                window._androidPromiseResolvers[promiseId](result);
                delete window._androidPromiseResolvers[promiseId];
                delete window._androidPromiseRejectors[promiseId];
            }
        };

        window._rejectAndroidPromise = function(promiseId, error) {
            if (window._androidPromiseRejectors[promiseId]) {
                window._androidPromiseRejectors[promiseId](new Error(error));
                delete window._androidPromiseResolvers[promiseId];
                delete window._androidPromiseRejectors[promiseId];
            }
        };

        window.AndroidBridgePromise = {
            showAlert: function(title, content, confirmText) {
                return new Promise((resolve, reject) => {
                    const promiseId = 'alert_' + Date.now() + Math.random().toString(36).substring(2);
                    window._androidPromiseResolvers[promiseId] = resolve;
                    window._androidPromiseRejectors[promiseId] = reject;
                    AndroidBridge.showAlert(title, content, confirmText, promiseId);
                });
            },
            showPrompt: function(title, tip, defaultText, validatorJsFunction) {
                return new Promise((resolve, reject) => {
                    const promiseId = 'prompt_' + Date.now() + Math.random().toString(36).substring(2);
                    window._androidPromiseResolvers[promiseId] = resolve;
                    window._androidPromiseRejectors[promiseId] = reject;
                    AndroidBridge.showPrompt(title, tip, defaultText, validatorJsFunction, promiseId);
                });
            },
            showSingleSelection: function(title, itemsJsonString, defaultSelectedIndex) {
                return new Promise((resolve, reject) => {
                    const promiseId = 'singleSelect_' + Date.now() + Math.random().toString(36).substring(2);
                    window._androidPromiseResolvers[promiseId] = resolve;
                    window._androidPromiseRejectors[promiseId] = reject;
                    AndroidBridge.showSingleSelection(title, itemsJsonString, defaultSelectedIndex, promiseId);
                });
            },
            saveImportedCourses: function(coursesJsonString) {
                return new Promise((resolve, reject) => {
                    const promiseId = 'saveCourses_' + Date.now() + Math.random().toString(36).substring(2);
                    window._androidPromiseResolvers[promiseId] = resolve;
                    window._androidPromiseRejectors[promiseId] = reject;
                    AndroidBridge.saveImportedCourses(coursesJsonString, promiseId);
                });
            },
            saveCourseConfig: function(configJsonString) {
                return new Promise((resolve, reject) => {
                    const promiseId = 'saveConfig_' + Date.now() + Math.random().toString(36).substring(2);
                    window._androidPromiseResolvers[promiseId] = resolve;
                    window._androidPromiseRejectors[promiseId] = reject;
                    AndroidBridge.saveCourseConfig(configJsonString, promiseId);
                });
            },
            savePresetTimeSlots: function(timeSlotsJsonString) {
                return new Promise((resolve, reject) => {
                    const promiseId = 'saveTimeSlots_' + Date.now() + Math.random().toString(36).substring(2);
                    window._androidPromiseResolvers[promiseId] = resolve;
                    window._androidPromiseRejectors[promiseId] = reject;
                    AndroidBridge.savePresetTimeSlots(timeSlotsJsonString, promiseId);
                });
            }
        };
    """, null)
}

fun WebView.captureLoginCredentialOnSubmit() {
    evaluateJavascript(
        """
        (function() {
            if (window._androidLoginCaptureInjected) return;
            window._androidLoginCaptureInjected = true;
            document.addEventListener('submit', function(event) {
                var form = event.target;
                var password = form && form.querySelector('input[type="password"]');
                if (!password || !password.value) return;
                var username = form.querySelector('input[autocomplete="username"], input[type="email"], input[name*="user" i], input[name*="account" i], input[type="text"]');
                if (!username || !username.value) return;
                AndroidBridge.saveLoginCredential(
                    window.location.origin,
                    username.name || username.id || '', username.value,
                    password.name || password.id || '', password.value
                );
            }, true);
        })();
        """.trimIndent(),
        null
    )
}

fun WebView.fillSavedLoginCredential(credential: com.kigenjaeger.zzuer.schedule.data.repository.SavedLoginCredential) {
    val usernameField = org.json.JSONObject.quote(credential.usernameField)
    val username = org.json.JSONObject.quote(credential.username)
    val passwordField = org.json.JSONObject.quote(credential.passwordField)
    val password = org.json.JSONObject.quote(credential.password)
    evaluateJavascript(
        """
        (function() {
            function field(name, fallback) {
                if (name) {
                    var escaped = window.CSS && CSS.escape ? CSS.escape(name) : name.replace(/(["\\])/g, '\\${'$'}1');
                    var named = document.querySelector('[name="' + escaped + '"], #' + escaped);
                    if (named) return named;
                }
                return document.querySelector(fallback);
            }
            function fill(element, value) {
                if (!element || element.value) return;
                var setter = Object.getOwnPropertyDescriptor(HTMLInputElement.prototype, 'value').set;
                setter.call(element, value);
                element.dispatchEvent(new Event('input', { bubbles: true }));
                element.dispatchEvent(new Event('change', { bubbles: true }));
            }
            fill(field($usernameField, 'input[autocomplete="username"], input[type="email"], input[name*="user" i], input[type="text"]'), $username);
            fill(field($passwordField, 'input[type="password"]'), $password);
        })();
        """.trimIndent(),
        null
    )
}
