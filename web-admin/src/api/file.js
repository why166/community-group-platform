import request from '@/utils/request'

/**
 * 文件上传API
 */

/**
 * 上传图片
 * @param {File} file 图片文件
 * @param {string} service 服务名称 (leader-service, product-service)
 */
export function uploadImage(file, service = 'product-service') {
  const formData = new FormData()
  formData.append('file', file)
  
  return request({
    url: `/${service}/api/file/upload`,
    method: 'post',
    data: formData,
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}

/**
 * 批量上传图片
 * @param {File[]} files 图片文件数组
 * @param {string} service 服务名称
 */
export function uploadImages(files, service = 'product-service') {
  const formData = new FormData()
  files.forEach(file => {
    formData.append('files', file)
  })
  
  return request({
    url: `/${service}/api/file/upload/batch`,
    method: 'post',
    data: formData,
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}
