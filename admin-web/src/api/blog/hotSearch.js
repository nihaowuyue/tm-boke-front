/**
 * @file 公开热搜榜单接口
 * @desc 读取后端每3小时缓存的各平台公开热搜前20排行
 * @author WorkBuddy
 * @create 2026-12-25
 * @version 1.0.0
 */
import request from '@/utils/request'

/**
 * 查询全部平台热搜榜单与采集时间
 * @returns {Promise} data 含 items 与 fetchTimes
 * @example getHotSearchList().then((res) => console.log(res.data))
 */
export function getHotSearchList() {
  return request.get('/blog/hotSearch/list')
}
