/**
 * @file 密码 RSA 加密
 * @desc 获取后端 RSA 公钥，将「密码|毫秒时间戳」加密后传输
 * @author WorkBuddy
 * @create 2026-12-26
 * @version 1.0.0
 */
import JSEncrypt from 'jsencrypt'
import { fetchPublicKey } from '@/api'

/**
 * 加密明文密码
 * @param {string} plainPassword 明文密码
 * @returns {Promise<string>} Base64 密文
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
