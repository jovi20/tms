(function (window) {
    var state = {
        scale: 1,
        rotate: 0,
        offsetX: 0,
        offsetY: 0,
        dragging: false,
        startX: 0,
        startY: 0,
        startOffsetX: 0,
        startOffsetY: 0,
        root: null
    };

    function getDocument() {
        try {
            if (window.top && window.top.document) {
                return window.top.document;
            }
        } catch (e) {}
        return window.document;
    }

    function ensureRoot() {
        var doc = getDocument();
        ensureStyle(doc);
        var root = doc.getElementById('cyImagePreviewMask');
        if (root) {
            state.root = root;
            return root;
        }
        root = doc.createElement('div');
        root.id = 'cyImagePreviewMask';
        root.className = 'cy-preview-mask';
        root.innerHTML = ''
            + '<div class="cy-preview-panel" onclick="event.stopPropagation()">'
            + '<div class="cy-preview-head">'
            + '<div class="cy-preview-title" id="cyPreviewTitle">图片预览</div>'
            + '<div class="cy-preview-tools" id="cyPreviewTools">'
            + '<button type="button" data-action="zoomOut">-</button>'
            + '<span class="cy-preview-scale" id="cyPreviewScale">100%</span>'
            + '<button type="button" data-action="zoomIn">+</button>'
            + '<button type="button" data-action="rotateLeft">↺</button>'
            + '<button type="button" data-action="rotateRight">↻</button>'
            + '<button type="button" data-action="reset">1:1</button>'
            + '<button type="button" data-action="close">×</button>'
            + '</div>'
            + '</div>'
            + '<div class="cy-preview-body" id="cyPreviewBody"></div>'
            + '</div>';
        root.onclick = close;
        root.querySelector('#cyPreviewTools').onclick = function (event) {
            var action = event.target.getAttribute('data-action');
            if (!action) return;
            if (action === 'zoomOut') zoom(-0.2);
            if (action === 'zoomIn') zoom(0.2);
            if (action === 'rotateLeft') rotate(-90);
            if (action === 'rotateRight') rotate(90);
            if (action === 'reset') reset();
            if (action === 'close') close();
        };
        doc.body.appendChild(root);
        state.root = root;
        return root;
    }

    function ensureStyle(doc) {
        if (doc.getElementById('cyImagePreviewStyle')) {
            return;
        }
        var link = doc.createElement('link');
        link.id = 'cyImagePreviewStyle';
        link.rel = 'stylesheet';
        link.href = getContextPath() + 'css/cy-image-preview.css?v=2026050902';
        doc.head.appendChild(link);
    }

    function getContextPath() {
        if (window.ctx) {
            return window.ctx;
        }
        try {
            if (window.top && window.top.ctx) {
                return window.top.ctx;
            }
        } catch (e) {}
        return '/';
    }

    function isPdf(url) {
        return /\.pdf($|\?)/i.test(url || '');
    }

    function open(url, options) {
        if (!url) {
            if (window.layer) window.layer.msg('暂无图片');
            return;
        }
        options = options || {};
        var root = ensureRoot();
        var doc = root.ownerDocument;
        var body = root.querySelector('#cyPreviewBody');
        var tools = root.querySelector('#cyPreviewTools');
        root.querySelector('#cyPreviewTitle').innerText = options.title || (isPdf(url) ? 'PDF预览' : '图片预览');
        resetState();
        if (isPdf(url)) {
            tools.style.display = 'none';
            body.innerHTML = '<iframe src="' + escapeAttr(url) + '"></iframe>';
        } else {
            tools.style.display = 'flex';
            body.innerHTML = '<img id="cyPreviewImage" src="' + escapeAttr(url) + '" alt="">';
            var img = body.querySelector('img');
            img.onwheel = function (event) {
                event.preventDefault();
                zoom(event.deltaY > 0 ? -0.1 : 0.1);
            };
            img.onmousedown = function (event) {
                state.dragging = true;
                state.startX = event.clientX;
                state.startY = event.clientY;
                state.startOffsetX = state.offsetX;
                state.startOffsetY = state.offsetY;
                img.style.cursor = 'grabbing';
            };
            doc.onmousemove = function (event) {
                if (!state.dragging) return;
                state.offsetX = state.startOffsetX + event.clientX - state.startX;
                state.offsetY = state.startOffsetY + event.clientY - state.startY;
                applyTransform();
            };
            doc.onmouseup = function () {
                state.dragging = false;
                if (img) img.style.cursor = 'grab';
            };
            applyTransform();
        }
        root.classList.add('show');
    }

    function resetState() {
        state.scale = 1;
        state.rotate = 0;
        state.offsetX = 0;
        state.offsetY = 0;
        state.dragging = false;
    }

    function zoom(step) {
        state.scale = Math.min(4, Math.max(0.4, state.scale + step));
        if (state.scale === 1) {
            state.offsetX = 0;
            state.offsetY = 0;
        }
        applyTransform();
    }

    function rotate(degree) {
        state.rotate = (state.rotate + degree) % 360;
        applyTransform();
    }

    function reset() {
        resetState();
        applyTransform();
    }

    function close() {
        var root = state.root || ensureRoot();
        root.classList.remove('show');
        root.querySelector('#cyPreviewBody').innerHTML = '';
        resetState();
    }

    function applyTransform() {
        var root = state.root;
        if (!root) return;
        var img = root.querySelector('#cyPreviewImage');
        if (!img) return;
        img.style.transform = 'translate(' + state.offsetX + 'px,' + state.offsetY + 'px) scale(' + state.scale + ') rotate(' + state.rotate + 'deg)';
        var label = root.querySelector('#cyPreviewScale');
        if (label) label.innerText = Math.round(state.scale * 100) + '%';
    }

    function escapeAttr(value) {
        return String(value || '').replace(/[&<>"']/g, function (ch) {
            return ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' })[ch];
        });
    }

    window.CyImagePreview = { open: open, close: close };
})(window);
