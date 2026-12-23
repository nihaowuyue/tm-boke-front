/**
 * @file 密码 RSA 加密工具
 * @desc 从后端获取 RSA 公钥，将「密码|毫秒时间戳」加密为 Base64 密文，防止明文传输与重放
 * @author WorkBuddy
 * @create 2026-12-23
 * @version 1.0.0
 */
import JSEncrypt from 'jsencrypt'
import { fetchPublicKey } from '@/api/auth'

/**
 * 用后端 RSA 公钥加密明文密码，附带时间戳防重放
 * @param {string} plainPassword 用户输入的明文密码
 * @returns {Promise<string>} Base64 密文，失败时抛出错误
 * @example encryptPassword('yourPassword').then((cipher) => login({ username, password: cipher }))
 */
export function encryptPassword(plainPassword) {
  return fetchPublicKey().then((res) => {
    if (res?.code != 1) {
      throw new Error(res?.message || res?.msg || '获取加密公钥失败')
    }
    const publicKey = res?.data?.publicKey
    if (!publicKey) {
      throw new Error('加密公钥为空')
    }
    const encryptor = new JSEncrypt()
    encryptor.setPublicKey(publicKey)
    const cipher = encryptor.encrypt(`${plainPassword}|${Date.now()}`)
    if (!cipher) {
      throw new Error('密码加密失败')
    }
    return cipher
  })
}
