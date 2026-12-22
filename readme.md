## 项目介绍

流金岁月博客系统是前后端分离的博客博客平台, 项目采用Spring Cloud + Vue 开发

- 项目源码地址： https://github.com/qingweico/golden-years-blog

### 项目技术栈

#### 后端技术栈

- Spring Cloud
- MyBatis-Plus
- JDK17
- MySQL
- Redis
- MySQL主从复制技术

#### 前端技术栈

- Vue
- ElementUI
- axios
- vue-router
- vuex
- vue-cli

#### 项目效果图

项目主站效果图

![image-20261222160055253](https://static-i0.oss-cn-shanghai.aliyuncs.com/pic/image-20261222160055253.png)

用户创作中心效果图

![image-20261222161913456](https://static-i0.oss-cn-shanghai.aliyuncs.com/pic/image-20261222161913456.png)

用户反馈

![image-20261222161957568](https://static-i0.oss-cn-shanghai.aliyuncs.com/pic/image-20261222161957568.png)

管理员登录界面

![image-20261222162031973](https://static-i0.oss-cn-shanghai.aliyuncs.com/pic/image-20261222162031973.png)

管理后台主页页面

![image-20261222162105676](https://static-i0.oss-cn-shanghai.aliyuncs.com/pic/image-20261222162105676.png)

后台文章管理页面

![image-20261222162258640](https://static-i0.oss-cn-shanghai.aliyuncs.com/pic/image-20261222162258640.png)

...

## 快速部署

- clone 项目到本地 `https://github.com/qingweico/golden-years-blog`
- 导入数据库脚本`golden-years-blog.sql`
- MySQL采用MySQL 8.0, 同样在application.yml 文件中将MySQL配置信息修改为自己的
- 项目启动前确保nacos已启动、redis已启动且可以正常访问
- 在项目的 application.yml 文件中, 将 Redis 配置改为自己的地址和密码
- 项目启动时需要启动的jar包括gateway、admin、files、article和user

至此, 服务端就启动完毕了, 接下来需要启动项目门户前端

进入vue-golden-years-web目录

```shell
# 安装依赖
npm install

# 在 localhost:9527 启动项目
npm run dev

# 打包项目
npm run build
```

项目管理端前端启动一样的过程, 进入vue-golden-years-admin目录, 参照前面的过程即可

## 参考

[蘑菇博客](https://gitee.com/moxi159753/mogu_blog_v2?_from=gitee_search)

[若依](https://github.com/yangzongzhuan/RuoYi-Vue)
