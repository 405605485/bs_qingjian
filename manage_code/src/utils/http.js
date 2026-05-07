import axios from 'axios'
import router from '../router/index'
import toolUtil from '@/utils/toolUtil'
import { ElMessage } from 'element-plus'

const http = axios.create({
    timeout: 1000 * 86400,
    withCredentials: false,
    baseURL: process.env.VUE_APP_BASE_API,
    headers: {
        'Content-Type': 'application/json; charset=utf-8'
    }
})

let isRefreshing = false
let pendingQueue = []

const flushPendingQueue = (newToken = '') => {
    pendingQueue.forEach((callback) => callback(newToken))
    pendingQueue = []
}

const clearLoginState = () => {
    toolUtil.storageClear()
    if (router.currentRoute.value.path !== '/login') {
        router.replace({ name: 'login' })
    }
}

const getErrorMsg = (payload, fallback = '请求失败，请稍后重试') => {
    if (!payload) return fallback
    if (typeof payload === 'string') return payload
    return payload.msg || payload.message || fallback
}

const getStatusErrorMsg = (status) => {
    if (status === 400) return '请求参数有误'
    if (status === 401) return '登录已过期，请重新登录'
    if (status === 403) return '暂无操作权限'
    if (status === 404) return '请求的接口不存在'
    if (status === 500) return '服务器异常，请稍后重试'
    if (status === 502 || status === 503) return '服务暂时不可用'
    return '网络异常，请检查网络连接'
}

const isLoginRequest = (source) => {
    const requestUrl = String(source?.config?.url || source?.url || '')
    return /\/login(\?|$)/.test(requestUrl)
}

http.interceptors.request.use(
    (config) => {
        const token = toolUtil.storageGet('Token')
        if (token) {
            config.headers.Token = token
        }
        return config
    },
    (error) => Promise.reject(error)
)

http.interceptors.response.use(
    (response) => {
        const payload = response.data
        if (!payload || typeof payload.code === 'undefined') {
            return response
        }

        if (payload.code === 0) {
            return response
        }

        if (payload.code !== 401) {
            // 登录页会基于角色给出更准确提示，这里避免展示后端原始乱码
            if (!isLoginRequest(response)) {
                ElMessage.error(getErrorMsg(payload))
            }
            return Promise.reject(response)
        }

        const originalRequest = response.config || {}
        const refreshToken = toolUtil.storageGet('RefreshToken')
        const isRefreshRequest = String(originalRequest.url || '').includes('/auth/refresh')

        if (!refreshToken || originalRequest.__isRetryRequest || isRefreshRequest) {
            clearLoginState()
            ElMessage.error(getErrorMsg(payload, '登录已过期，请重新登录'))
            return Promise.reject(response)
        }

        if (isRefreshing) {
            return new Promise((resolve, reject) => {
                pendingQueue.push((newToken) => {
                    if (!newToken) {
                        reject(response)
                        return
                    }
                    originalRequest.headers = originalRequest.headers || {}
                    originalRequest.headers.Token = newToken
                    originalRequest.__isRetryRequest = true
                    resolve(http(originalRequest))
                })
            })
        }

        isRefreshing = true
        return axios({
            url: `${process.env.VUE_APP_BASE_API}/auth/refresh`,
            method: 'post',
            headers: {
                'Refresh-Token': refreshToken,
                'Content-Type': 'application/json; charset=utf-8'
            }
        }).then((refreshRes) => {
            const refreshData = refreshRes.data || {}
            if (refreshData.code !== 0 || !refreshData.token) {
                throw new Error(getErrorMsg(refreshData, '刷新令牌失败'))
            }

            toolUtil.storageSet('Token', refreshData.token)
            if (refreshData.refreshToken) {
                toolUtil.storageSet('RefreshToken', refreshData.refreshToken)
            }

            flushPendingQueue(refreshData.token)
            originalRequest.headers = originalRequest.headers || {}
            originalRequest.headers.Token = refreshData.token
            originalRequest.__isRetryRequest = true
            return http(originalRequest)
        }).catch((error) => {
            flushPendingQueue('')
            clearLoginState()
            ElMessage.error('登录已过期，请重新登录')
            return Promise.reject(error)
        }).finally(() => {
            isRefreshing = false
        })
    },
    (error) => {
        if (isLoginRequest(error)) {
            // 登录页会自行输出角色化提示，这里不重复弹窗
            return Promise.reject(error)
        }
        if (error && error.response) {
            ElMessage.error(getStatusErrorMsg(error.response.status))
        } else if (error && error.message) {
            ElMessage.error(error.message)
        }
        return Promise.reject(error)
    }
)

export default http
