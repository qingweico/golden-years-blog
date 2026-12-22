import axios from 'axios'
import {getCookie} from "@/utils/cookie";
import {Loading, Message} from 'element-ui'

const service = axios.create({
    baseURL: '',
    timeout: 10000
})

let requestNum = 0;
let loading = null;

function finishRequest(config) {
    if (!config || !config.foregroundLoading) return;
    requestNum = Math.max(0, requestNum - 1);
    if (requestNum === 0 && loading) {
        loading.close();
        loading = null;
    }
}

function showError(message) {
    Message({message, type: 'error', duration: 5000});
}

service.interceptors.request.use(config => {
    const token = getCookie("token");
    if (token !== null) {
        config.headers.Authorization = token;
    }
    if (!config.background && config.fullscreenLoading !== false) {
        if (!loading) {
            loading = Loading.service({fullscreen: true, text: '正在努力加载中'});
        }
        config.foregroundLoading = true;
        requestNum++;
    }
    return config;
});

service.interceptors.response.use(response => {
    finishRequest(response.config);
    const res = response.data;
    if (response.config.responseType === 'blob') {
        return res;
    }
    if (res && (res.success || (response.config.returnInvalidSession && res.code === 502)
        || (response.config.acceptedCodes && response.config.acceptedCodes.includes(res.code)))) {
        return res;
    }
    const message = (res && res.msg) || '请求失败, 请稍后再试';
    if (!response.config.background) showError(message);
    return Promise.reject(new Error(message));
}, error => {
    if (error.config) {
        finishRequest(error.config);
    }
    if (axios.isCancel(error)) {
        return Promise.reject(error);
    }

    const response = error.response;
    const status = response && response.status;
    const body = response && response.data;
    let message = body && (body.msg || body.message);
    if (!message) {
        if (error.code === 'ECONNABORTED' || /timeout/i.test(error.message || '')) {
            message = '请求超时, 请稍后再试';
        } else if (error.message === 'Network Error') {
            message = '后端接口连接异常';
        } else {
            message = status ? '接口请求失败（' + status + '）' : '请求失败, 请稍后再试';
        }
    }
    if (!error.config || !error.config.background) showError(message);
    return Promise.reject(error);
});

export default service
