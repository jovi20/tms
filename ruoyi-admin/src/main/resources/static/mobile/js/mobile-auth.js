(function () {
    var LOGIN_PATH = '/mobile/app-login';
    var RESET_PATH = '/mobile/app-reset-password';
    var TOKEN_KEY = 'mobileAuthToken';
    var EMPLOYEE_KEY = 'employeeId';
    var RESET_KEY = 'mobileResetRequired';

    function currentPath() {
        return window.location.pathname;
    }

    function isAuthPage() {
        var path = currentPath();
        return path === LOGIN_PATH || path === RESET_PATH;
    }

    function getToken() {
        return localStorage.getItem(TOKEN_KEY) || '';
    }

    function getEmployeeId() {
        return localStorage.getItem(EMPLOYEE_KEY) || '';
    }

    function setSession(data) {
        if (!data) {
            return;
        }
        if (data.token) {
            localStorage.setItem(TOKEN_KEY, data.token);
        }
        if (data.employeeId) {
            localStorage.setItem(EMPLOYEE_KEY, data.employeeId);
        }
        localStorage.setItem(RESET_KEY, data.resetRequired ? '1' : '0');
    }

    function clearSession() {
        localStorage.removeItem(TOKEN_KEY);
        localStorage.removeItem(EMPLOYEE_KEY);
        localStorage.removeItem(RESET_KEY);
    }

    function redirectToLogin() {
        if (currentPath() !== LOGIN_PATH) {
            window.location.href = LOGIN_PATH;
        }
    }

    function redirectToReset() {
        if (currentPath() !== RESET_PATH) {
            window.location.href = RESET_PATH;
        }
    }

    function ensureLogin() {
        if (isAuthPage()) {
            return;
        }
        if (!getToken() || !getEmployeeId()) {
            redirectToLogin();
            return;
        }
        if (localStorage.getItem(RESET_KEY) === '1') {
            redirectToReset();
        }
    }

    function shouldAttach(url) {
        if (!url) {
            return false;
        }
        var urlText = String(url);
        if (urlText.indexOf('/mobile/') === 0 || urlText.indexOf('/chengyun/city/mobile') === 0) {
            return true;
        }
        try {
            var parsed = new URL(urlText, window.location.origin);
            return parsed.origin === window.location.origin;
        } catch (e) {
            return false;
        }
    }

    function authHeaders(headers, url) {
        headers = new Headers(headers || {});
        if (shouldAttach(url)) {
            var token = getToken();
            var employeeId = getEmployeeId();
            if (token) {
                headers.set('X-Mobile-Token', token);
            }
            if (employeeId) {
                headers.set('X-Mobile-Employee-Id', employeeId);
            }
        }
        return headers;
    }

    function handleAuthResponse(response) {
        if (!response || (response.status !== 401 && response.status !== 403)) {
            return response;
        }
        response.clone().json().then(function (result) {
            if (result && result.resetRequired) {
                localStorage.setItem(RESET_KEY, '1');
                redirectToReset();
                return;
            }
            clearSession();
            redirectToLogin();
        }).catch(function () {
            clearSession();
            redirectToLogin();
        });
        return response;
    }

    if (window.fetch) {
        var originalFetch = window.fetch;
        window.fetch = function (input, init) {
            init = init || {};
            var url = typeof input === 'string' ? input : input && input.url;
            init.headers = authHeaders(init.headers, url);
            return originalFetch(input, init).then(handleAuthResponse);
        };
    }

    var originalOpen = XMLHttpRequest.prototype.open;
    var originalSend = XMLHttpRequest.prototype.send;
    XMLHttpRequest.prototype.open = function (method, url) {
        this.__mobileAuthUrl = url;
        return originalOpen.apply(this, arguments);
    };
    XMLHttpRequest.prototype.send = function () {
        if (shouldAttach(this.__mobileAuthUrl)) {
            var token = getToken();
            var employeeId = getEmployeeId();
            if (token) {
                this.setRequestHeader('X-Mobile-Token', token);
            }
            if (employeeId) {
                this.setRequestHeader('X-Mobile-Employee-Id', employeeId);
            }
        }
        this.addEventListener('load', function () {
            if (this.status === 401 || this.status === 403) {
                try {
                    var result = JSON.parse(this.responseText || '{}');
                    if (result.resetRequired) {
                        localStorage.setItem(RESET_KEY, '1');
                        redirectToReset();
                    } else {
                        clearSession();
                        redirectToLogin();
                    }
                } catch (e) {
                    clearSession();
                    redirectToLogin();
                }
            }
        });
        return originalSend.apply(this, arguments);
    };

    window.MobileAuth = {
        getToken: getToken,
        getEmployeeId: getEmployeeId,
        setSession: setSession,
        clearSession: clearSession,
        redirectToLogin: redirectToLogin,
        redirectToReset: redirectToReset
    };

    ensureLogin();
})();
