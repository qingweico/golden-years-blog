import request from '@/utils/request'

export function getUserList(params) {
    return request({
        url: '/user/query',
        method: 'get',
        params
    })
}

/**添加或者修改用户信息*/
export function saveOrUpdate(params) {
    return request({
        url: '/user/updateUserInfo',
        method: 'post',
        data: params
    })
}

/**重置用户密码*/
export function resetPassword(params) {
    return request({
        url: '/user/resetPassword/' + params,
        method: 'post'
    })
}

/**用户头像上传*/
export function uploadFace(params) {
    return request({
        url: '/fs/uploadFace',
        headers: {'Content-Type': 'multipart/form-data',},
        method: 'post',
        data: params
    })
}

/**冻结或者解冻用户*/
export function freezeOrNot(params) {
    return request({
        url: '/user/changeUserStatus',
        method: 'post',
        data: params
    })
}