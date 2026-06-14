/**
 * @description 封装 axios 网络请求
 */

import axios from "axios";
import router from "@/router";
import { isPublicAuthPage } from "@/utils/publicPages";

let hasLoginMessageBox = false // 是否已有登录提示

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
        const errMsg = data.msg || data.message
        localStorage.removeItems()
        const routePath = router.currentRoute.value?.path
        const onPublicPage = isPublicAuthPage(routePath)
        if (!hasLoginMessageBox && !onPublicPage) {
          let url = response.config.url || ''
          let isSession = /\/session$/.test(url) // session接口
          let isSort2 = /\/autoSort2$/.test(url) // 智能推荐2接口
          if (!isSession && !isSort2) {
            hasLoginMessageBox = true
            ElMessageBox.confirm('需要登录，是否前往登录界面？', '登录提示', {
              confirmButtonText: '确定',
              cancelButtonText: '取消',
              type: 'warning',
            })
              .then(() => {
                hasLoginMessageBox = false
                router.push({
                  path: '/login',
                  query: {
                    redirect: window.location.hash.replace(/^#/, ''), // hash去掉#
                  },
                })
              })
              .catch(() => {
                hasLoginMessageBox = false
              })
          }
        }
        return Promise.reject(errMsg ? { ...data, msg: errMsg } : data);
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
    if (isSession) {
      localStorage.removeItems();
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
      const msg = data.msg || data.message
      return Promise.reject({ ...data, msg });
    }

    return Promise.reject(error);
  }
);
export default http;
