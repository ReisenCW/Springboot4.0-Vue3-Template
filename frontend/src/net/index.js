import axios from "axios";
import { ElMessage } from "element-plus";

const defaultFailureCallback = (message, status) => {
    ElMessage({
        message: (message || "请求失败") + ` (状态码: ${status})`,
        type: "warning",
    });
};

const defaultError = () => {
    ElMessage({
        message: "发生了一些错误，请联系管理员",
        type: "error",
    });
};

function post(url, data, successCallback, failureCallback = defaultFailureCallback, error = defaultError) {
    axios.post(url, new URLSearchParams(data), {
        headers: {
            "Content-Type": "application/x-www-form-urlencoded"
        },
        withCredentials: true
    }).then(({data}) => {
        if (data.success) {
            successCallback(data.message, data.status);
        } else {
            failureCallback(data.message, data.status);
        }
    }).catch(error);
}

function get(url, successCallback, failureCallback = defaultFailureCallback, error = defaultError) {
    axios.get(url, {
        withCredentials: true
    }).then(({data}) => {
        if (data.success) {
            successCallback(data.message, data.status);
        } else {
            failureCallback(data.message, data.status);
        }
    }).catch(error);
}

export { post, get };