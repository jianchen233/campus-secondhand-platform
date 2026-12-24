export const goodsStatus = { 0: '待审核', 1: '在售', 2: '已下架', 3: '已售出', 4: '违规下架', 5: '交易锁定中' }
export const orderStatus = { 0: '待支付', 1: '待发货', 2: '待收货', 3: '已完成', 4: '已取消', 5: '纠纷处理中' }
export const userStatus = { 0: '已封禁', 1: '正常', 2: '待审核' }
export const roleText = { BUYER: '买家', SELLER: '卖家', ADMIN: '管理员' }
export const parseImages = text => text ? String(text).split(',').map(x => x.trim()).filter(Boolean) : []
export const cover = goods => parseImages(goods?.images)[0] || 'https://placehold.co/640x420/eef2f8/708090?text=校园闲置'
export const money = value => `¥${Number(value || 0).toFixed(2)}`
export const dateText = value => value ? String(value).replace('T', ' ').slice(0, 16) : '-'