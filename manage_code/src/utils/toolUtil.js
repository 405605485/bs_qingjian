import { ElMessage, ElNotification } from 'element-plus'
import menu from './menu'
import CryptoJS from './cryptojs.js'

const KEY = '1234567890123456'
const IV = 'abcdefghijklmnop'

const toolUtil = {
    message(msg, type, close = null) {
        ElMessage({
            message: msg,
            type,
            duration: 2500,
            onClose() {
                if (close) {
                    close()
                }
            }
        })
    },
    notify(title, msg, type = 'success', close = null) {
        ElNotification({
            title,
            message: msg,
            type,
            onClose() {
                if (close) {
                    close()
                }
            }
        })
    },
    storageSet(key, value) {
        localStorage.setItem(key, value)
    },
    storageGet(key) {
        return localStorage.getItem(key) || ''
    },
    storageGetObj(key) {
        const raw = localStorage.getItem(key)
        return raw ? JSON.parse(raw) : null
    },
    storageRemove(key) {
        localStorage.removeItem(key)
    },
    storageClear() {
        ;[
            'Token',
            'RefreshToken',
            'role',
            'sessionTable',
            'adminName',
            'userid'
        ].forEach((key) => localStorage.removeItem(key))
    },
    sanitizeText(value) {
        if (value === null || value === undefined) return ''
        return String(value)
            .replace(/<script[\s\S]*?>[\s\S]*?<\/script>/gi, '')
            .replace(/javascript:/gi, '')
            .replace(/on\w+\s*=/gi, '')
            .replace(/[<>]/g, '')
            .trim()
    },
    sanitizeObject(payload = {}, fields = []) {
        const next = { ...payload }
        fields.forEach((key) => {
            if (Object.prototype.hasOwnProperty.call(next, key)) {
                next[key] = toolUtil.sanitizeText(next[key])
            }
        })
        return next
    },
    sanitizeHtml(html) {
        if (html === null || html === undefined) return ''
        let cleaned = String(html)
            .replace(/<script[\s\S]*?>[\s\S]*?<\/script>/gi, '')
            .replace(/<iframe[\s\S]*?>[\s\S]*?<\/iframe>/gi, '')
            .replace(/<object[\s\S]*?>[\s\S]*?<\/object>/gi, '')
            .replace(/<embed[\s\S]*?>[\s\S]*?<\/embed>/gi, '')
            .replace(/\son\w+\s*=\s*(['"]).*?\1/gi, '')
            .replace(/\son\w+\s*=\s*[^\s>]+/gi, '')
            .replace(/javascript:/gi, '')
            .replace(/vbscript:/gi, '')

        const allowedTags = ['p', 'br', 'b', 'strong', 'i', 'em', 'u', 'ul', 'ol', 'li', 'blockquote', 'h1', 'h2', 'h3', 'h4', 'h5', 'h6', 'span', 'div', 'img', 'a']

        cleaned = cleaned.replace(/<\/?([a-z0-9-]+)([^>]*)>/gi, (match, tagName, attrs) => {
            const name = String(tagName).toLowerCase()
            if (!allowedTags.includes(name)) return ''
            if (match.startsWith('</')) return `</${name}>`

            let safeAttrs = String(attrs || '')
                .replace(/\sstyle\s*=\s*(['"]).*?\1/gi, '')
                .replace(/\sclass\s*=\s*(['"]).*?\1/gi, '')

            if (name === 'a') {
                const hrefMatch = safeAttrs.match(/\shref\s*=\s*(['"])(.*?)\1/i)
                const href = hrefMatch ? hrefMatch[2] : '#'
                const safeHref = /^(https?:|\/|#)/i.test(href) ? href : '#'
                return `<a href="${safeHref}" target="_blank" rel="noopener noreferrer">`
            }

            if (name === 'img') {
                const srcMatch = safeAttrs.match(/\ssrc\s*=\s*(['"])(.*?)\1/i)
                const src = srcMatch ? srcMatch[2] : ''
                const safeSrc = /^(https?:|\/|data:image\/)/i.test(src) ? src : ''
                return safeSrc ? `<img src="${safeSrc}" alt="image" />` : ''
            }

            return `<${name}>`
        })

        return cleaned.trim()
    },
    isEmail(value) {
        return /^([a-zA-Z0-9_-])+@([a-zA-Z0-9_-])+((\.[a-zA-Z0-9_-]{2,3}){1,2})$/.test(value)
    },
    isMobile(value) {
        return /^(0|86|17951)?(13[0-9]|15[012356789]|16[6]|19[89]|17[01345678]|18[0-9]|14[579])[0-9]{8}$/.test(value)
    },
    isPhone(value) {
        return /^([0-9]{3,4}-)?[0-9]{7,8}$/.test(value)
    },
    isURL(value) {
        return /^http[s]?:\/\/.*/.test(value)
    },
    isNumber(value) {
        return /(^-?[+-]?([0-9]*\.?[0-9]+|[0-9]+\.?[0-9]*)([eE][+-]?[0-9]+)?$)|(^$)/.test(value)
    },
    isIntNumer(value) {
        return /(^-?\d+$)|(^$)/.test(value)
    },
    checkIdCard(value) {
        return /(^\d{15}$)|(^\d{18}$)|(^\d{17}(\d|X|x)$)/.test(value)
    },
    isAuth(tableName, key) {
        const role = toolUtil.storageGet('role')
        if (!role) {
            return false
        }

        const menus = menu.list()
        if (!menus || !menus.length) {
            return false
        }

        for (let i = 0; i < menus.length; i += 1) {
            if (menus[i].roleName !== role || !menus[i].backMenu || !menus[i].backMenu.length) {
                continue
            }

            for (let j = 0; j < menus[i].backMenu.length; j += 1) {
                const menuGroup = menus[i].backMenu[j]
                if (!menuGroup.child || !menuGroup.child.length) {
                    continue
                }

                for (let k = 0; k < menuGroup.child.length; k += 1) {
                    const menuItem = menuGroup.child[k]
                    const buttons = Array.isArray(menuItem.buttons) ? menuItem.buttons.join(',') : ''
                    if (tableName.split('/').length > 1) {
                        if (tableName.split('/')[0] === menuItem.tableName && tableName.split('/')[1] === menuItem.menuJump) {
                            return buttons.indexOf(key) !== -1
                        }
                    } else {
                        if (tableName === 'orders' && menuItem.tableName === 'orders' && !menuItem.menuJump) {
                            return buttons.indexOf(key) !== -1
                        }
                        if (tableName !== 'orders' && tableName === menuItem.tableName) {
                            return buttons.indexOf(key) !== -1
                        }
                    }
                }
            }
        }

        return false
    },
    getCurDateTime() {
        const currentTime = new Date()
        const year = currentTime.getFullYear()
        const month = currentTime.getMonth() + 1 < 10 ? `0${currentTime.getMonth() + 1}` : currentTime.getMonth() + 1
        const day = currentTime.getDate() < 10 ? `0${currentTime.getDate()}` : currentTime.getDate()
        const hour = currentTime.getHours() < 10 ? `0${currentTime.getHours()}` : currentTime.getHours()
        const minute = currentTime.getMinutes() < 10 ? `0${currentTime.getMinutes()}` : currentTime.getMinutes()
        const second = currentTime.getSeconds() < 10 ? `0${currentTime.getSeconds()}` : currentTime.getSeconds()
        return `${year}-${month}-${day} ${hour}:${minute}:${second}`
    },
    getCurDate() {
        const currentTime = new Date()
        const year = currentTime.getFullYear()
        const month = currentTime.getMonth() + 1 < 10 ? `0${currentTime.getMonth() + 1}` : currentTime.getMonth() + 1
        const day = currentTime.getDate() < 10 ? `0${currentTime.getDate()}` : currentTime.getDate()
        return `${year}-${month}-${day}`
    },
    encryptDes(message) {
        const keyHex = CryptoJS.enc.Utf8.parse(KEY)
        return CryptoJS.DES.encrypt(message, keyHex, {
            mode: CryptoJS.mode.ECB,
            padding: CryptoJS.pad.Pkcs7
        }).toString()
    },
    decryptDes(ciphertext) {
        const keyHex = CryptoJS.enc.Utf8.parse(KEY)
        const decrypted = CryptoJS.DES.decrypt({
            ciphertext: CryptoJS.enc.Base64.parse(ciphertext)
        }, keyHex, {
            mode: CryptoJS.mode.ECB,
            padding: CryptoJS.pad.Pkcs7
        })
        return decrypted.toString(CryptoJS.enc.Utf8)
    },
    encryptAes(message) {
        return CryptoJS.AES.encrypt(message, CryptoJS.enc.Utf8.parse(KEY), {
            mode: CryptoJS.mode.CBC,
            padding: CryptoJS.pad.Pkcs7,
            iv: CryptoJS.enc.Utf8.parse(IV)
        }).toString()
    },
    decryptAes(message) {
        const bytes = CryptoJS.AES.decrypt(message, CryptoJS.enc.Utf8.parse(KEY), {
            mode: CryptoJS.mode.CBC,
            padding: CryptoJS.pad.Pkcs7,
            iv: CryptoJS.enc.Utf8.parse(IV)
        })
        return bytes.toString(CryptoJS.enc.Utf8)
    }
}

export default toolUtil
