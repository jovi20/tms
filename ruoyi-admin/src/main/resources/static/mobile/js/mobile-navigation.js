(function () {
    var MOBILE_PREFIX = '/mobile';

    function fallbackOrHome(fallbackUrl) {
        return normalizeUrl(fallbackUrl || '/mobile/index', '/mobile/index');
    }

    function normalizeUrl(url, fallbackUrl) {
        var fallback = fallbackUrl || '/mobile/index';
        if (!url) {
            return fallback;
        }
        try {
            var parsed = new URL(String(url), window.location.origin);
            if (parsed.origin !== window.location.origin) {
                return fallback;
            }
            if (parsed.pathname !== MOBILE_PREFIX && parsed.pathname.indexOf(MOBILE_PREFIX + '/') !== 0) {
                return fallback;
            }
            return parsed.pathname + parsed.search + parsed.hash;
        } catch (e) {
            return fallback;
        }
    }

    function currentUrl() {
        return window.location.pathname + window.location.search + window.location.hash;
    }

    function currentReturnUrl(fallbackUrl) {
        var params = new URLSearchParams(window.location.search);
        return normalizeUrl(params.get('returnUrl'), fallbackOrHome(fallbackUrl));
    }

    function withReturnUrl(targetUrl, returnUrl) {
        var target = normalizeUrl(targetUrl, '/mobile/index');
        var source = normalizeUrl(returnUrl || currentUrl(), '/mobile/index');
        var parsed = new URL(target, window.location.origin);
        parsed.searchParams.set('returnUrl', source);
        return parsed.pathname + parsed.search + parsed.hash;
    }

    function goBack(fallbackUrl) {
        window.location.href = currentReturnUrl(fallbackUrl);
    }

    function bindBackButtons() {
        var buttons = document.querySelectorAll('[data-mobile-back]');
        Array.prototype.forEach.call(buttons, function (button) {
            button.addEventListener('click', function (event) {
                event.preventDefault();
                goBack(button.getAttribute('data-fallback-url'));
            });
        });
    }

    window.MobileNav = {
        goBack: goBack,
        withReturnUrl: withReturnUrl,
        currentReturnUrl: currentReturnUrl,
        currentUrl: currentUrl,
        normalizeUrl: normalizeUrl
    };

    if (document.readyState === 'loading') {
        document.addEventListener('DOMContentLoaded', bindBackButtons);
    } else {
        bindBackButtons();
    }
})();
