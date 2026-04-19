function ajaxRequest(url, method, data, callback) {
    var xhr = new XMLHttpRequest();
    xhr.open(method, url, true);
    xhr.setRequestHeader('Content-Type', 'application/json');
    xhr.onreadystatechange = function () {
        if (xhr.readyState === 4) {
            if (xhr.status === 200) {
                var result = JSON.parse(xhr.responseText);
                if (callback) callback(result);
            } else if (xhr.status === 401) {
                window.location.href = '/login';
            } else {
                if (callback) callback({code: 500, message: '请求失败', data: null});
            }
        }
    };
    if (data) {
        xhr.send(JSON.stringify(data));
    } else {
        xhr.send();
    }
}

function ajaxPost(url, data, callback) {
    ajaxRequest(url, 'POST', data, callback);
}

function ajaxGet(url, callback) {
    var xhr = new XMLHttpRequest();
    xhr.open('GET', url, true);
    xhr.onreadystatechange = function () {
        if (xhr.readyState === 4) {
            if (xhr.status === 200) {
                var result = JSON.parse(xhr.responseText);
                if (callback) callback(result);
            } else if (xhr.status === 401) {
                window.location.href = '/login';
            }
        }
    };
    xhr.send();
}

function ajaxPostForm(url, params, callback) {
    var xhr = new XMLHttpRequest();
    xhr.open('POST', url, true);
    xhr.setRequestHeader('Content-Type', 'application/x-www-form-urlencoded');
    xhr.onreadystatechange = function () {
        if (xhr.readyState === 4) {
            if (xhr.status === 200) {
                var result = JSON.parse(xhr.responseText);
                if (callback) callback(result);
            } else if (xhr.status === 401) {
                window.location.href = '/login';
            }
        }
    };
    xhr.send(params);
}

function showMessage(msg, type) {
    var alertDiv = document.createElement('div');
    alertDiv.className = 'alert alert-' + (type || 'info');
    alertDiv.textContent = msg;
    var container = document.querySelector('.container') || document.body;
    container.insertBefore(alertDiv, container.firstChild);
    setTimeout(function () {
        alertDiv.remove();
    }, 3000);
}

function confirmAction(msg) {
    return confirm(msg);
}

function showModal(id) {
    document.getElementById(id).classList.add('active');
}

function hideModal(id) {
    document.getElementById(id).classList.remove('active');
}
