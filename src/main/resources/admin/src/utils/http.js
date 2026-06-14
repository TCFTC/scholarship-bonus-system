/**
 * @description 封装 axios 网络请求
 */

import axios from "axios";
import router from "@/router";
import { isPublicAuthPage } from "@/utils/publicPages";

const http = axios.create({
  // 如果请求时间超过 `timeout` 的值，则请求会被中断
  timeout: 1000 * 60,

  // 表示跨域请求时是否需要使用凭证
  withCredentials: true,

  // `baseURL` 将自动加在 `url` 前面，除非 `url` 是一个绝对 URL
  baseURL: "/springboot",

  headers: {
    "Content-Type": "application/json; charset=utf-8",
  },
});

// 请求拦截
http.interceptors.request.use(
  (config) => {
    config.headers["Token"] = localStorage.getItem("Token"); // 请求头带上token
    return config;
  },
  (error) => {
    return Promise.reject(error);
  }
);

// 响应拦截
http.interceptors.response.use(
  (response) => {
    let data = response.data;

    // 文件类型，没有code，直接成功返回（排除 JSON 错误体）
    if (response.config.responseType === "blob") {
      const ct = response.headers["content-type"] || "";
      if (ct.includes("application/json") || (data instanceof Blob && data.type && data.type.includes("application/json"))) {
        return Promise.reject({ msg: "文件下载失败" });
      }
      return data;
    }

    switch (data.code) {
      //  0是请求成功的code
      case 0:
        return data;

      // 401需要是用户没有登录
      case 401: {
        const errMsg = data.msg || data.message || '登录凭证失效，请先登录'
        localStorage.removeItems();
        const onPublicPage = isPublicAuthPage(router.currentRoute.value?.path)
        if (!onPublicPage) {
          ElMessage({
            message: errMsg,
            grouping: true,
            type: 'error',
          })
          router.push("/login");
        }
        return Promise.reject({ ...data, msg: errMsg });
      }

      default: {
        const errMsg = data.msg || data.message
        return Promise.reject(errMsg ? { ...data, msg: errMsg } : data);
      }
    }
  },
  (error) => {
    const url = error.config?.url || "";
    const isSession = /\/session$/.test(url);
    if (isSession && !isPublicAuthPage(router.currentRoute.value?.path)) {
      localStorage.removeItems();
      router.push("/login");
    }

    if (!error.response) {
      return Promise.reject({
        msg: "无法连接后端服务，请确认 Spring Boot 已在 8080 端口启动，且前端通过 Vite 代理访问",
      });
    }

    const data = error.response.data;
    if (data instanceof Blob) {
      return data.text().then((text) => {
        try {
          const json = JSON.parse(text);
          return Promise.reject({ msg: json.msg || json.message || "请求失败" });
        } catch {
          const status = error.response?.status;
          const hint =
            status === 404
              ? "资源不存在"
              : status === 401
                ? "请先登录"
                : `HTTP ${status || "错误"}`;
          return Promise.reject({ msg: hint });
        }
      });
    }
    if (data && typeof data === "object" && (data.msg || data.message)) {
      return Promise.reject({ ...data, msg: data.msg || data.message });
    }

    return Promise.reject(error);
  }
);
export default http;
