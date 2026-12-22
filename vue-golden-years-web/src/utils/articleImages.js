import {uploadBlogPic, uploadCommentPic} from '@/api/center'

export async function uploadArticleImages(files) {
  if (!files.length || files.length > 10) throw new Error('每次请选择 1 到 10 张图片')
  return uploadImages(files, uploadBlogPic)
}

export async function uploadCommentImage(file) {
  const [url] = await uploadImages([file], uploadCommentPic)
  return url
}

async function uploadImages(files, upload) {
  const data = new FormData()
  files.forEach(file => {
    // 部分剪贴板截图没有文件名, 用 MIME 类型补全上传文件名 
    let name = file.name
    if (!name || !name.includes('.')) {
      if (file.type === 'image/png') name = 'clipboard.png'
      if (file.type === 'image/jpeg') name = 'clipboard.jpg'
    }
    if (!file.size || !/\.(jpe?g|png)$/i.test(name)) {
      throw new Error('请选择非空的 JPG 或 PNG 图片')
    }
    data.append('files', file, name)
  })
  const {data: urls} = await upload(data)
  if (!Array.isArray(urls) || urls.length !== files.length ||
      urls.some(url => typeof url !== 'string' || !/^https?:\/\/.+\/fs\/media\/[\w-]+$/i.test(url))) {
    throw new Error('图片上传未完成, 请重试')
  }
  return urls
}

// 粘贴图文时保留其他内容和图片属性, 只替换内嵌图片的 src 
export async function uploadInlineImages(html) {
  if (!html || !/(?:data|blob|file):/i.test(html)) return html
  const template = document.createElement('template')
  template.innerHTML = html
  const images = Array.from(template.content.querySelectorAll('img[src]'))
    .filter(img => /^(?:data|blob|file):/i.test(img.getAttribute('src').trim()))
  if (!images.length) return html

  const files = images.map((image, index) => {
    const src = image.getAttribute('src').trim()
    const match = /^data:image\/(png|jpe?g);base64,/i.exec(src)
    if (!match) throw new Error('正文含有临时图片或不支持的格式, 请重新上传 JPG 或 PNG 图片')
    const ext = match[1].toLowerCase() === 'png' ? 'png' : 'jpg'
    let binary
    try {
      binary = atob(src.slice(match[0].length))
    } catch {
      throw new Error('内嵌图片数据不完整, 请重新上传')
    }
    const bytes = Uint8Array.from(binary, ch => ch.charCodeAt(0))
    return new File([bytes], 'image-' + index + '.' + ext, {type: ext === 'png' ? 'image/png' : 'image/jpeg'})
  })
  const urls = await uploadArticleImages(files)
  images.forEach((image, i) => image.setAttribute('src', urls[i]))
  return template.innerHTML
}
