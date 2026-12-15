# dxxkxt 部署文档（HTTPS 方案）

---

## 一、准备目录结构

```bash
mkdir -p /usr/local/nginx/conf
mkdir -p /usr/local/nginx/cert
mkdir -p /usr/local/nginx/html/dxxkxt
mkdir -p /usr/local/nginx/log
```

---

## 二、准备 nginx.conf 主配置

如果 fjycxt 已经部署过，`nginx.conf` 和证书都已存在，**这一步可以跳过**。如果还没生成：

```bash
docker run --rm nginx cat /etc/nginx/nginx.conf > /usr/local/nginx/conf/nginx.conf
ls -l /usr/local/nginx/conf/nginx.conf
```

> 确认是**文件**不是目录；如果变成目录，先 `rm -rf` 再重新生成。

---

## 三、准备 dxxkxt.conf 站点配置

```bash
vi /usr/local/nginx/conf/dxxkxt.conf
```

内容：

```nginx
# HTTP 跳 HTTPS
server {
    listen 81;
    server_name localhost;
    return 301 https://$host:8443$request_uri;
}

# HTTPS 主站
server {
    listen 444 ssl;
    server_name localhost;

    ssl_certificate     /etc/nginx/cert/local.crt;
    ssl_certificate_key /etc/nginx/cert/local.key;

    location / {
        root   /usr/share/nginx/html/dxxkxt;
        index  index.html index.htm;
        try_files $uri $uri/ /index.html;
    }

    location /api/ {
        proxy_pass http://172.20.10.7:8090/;
        proxy_ssl_verify off;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;
    }
}
```

> 说明：
> - 容器内 HTTP 监听 `81`，HTTPS 监听 `444`，与 fjycxt 的 80/443 不冲突。
> - 跳转目标写 `https://$host:8443`，因为容器 444 映射到宿主机 8443。
> - `server_name localhost` 不用改，两个站点靠端口区分，不靠域名区分。
> - 后端是 HTTP，所以 `proxy_pass http://172.20.10.7:8090/;`；`proxy_ssl_verify off;` 在 HTTP 反代下多余但无害，可保留。
> - 只保留这一套（81 跳转 + 444 ssl），不要同时写 `listen 80` 静态服务，避免端口冲突。

---

## 四、放证书

如果 fjycxt 已部署，证书已在 `/usr/local/nginx/cert/`，**跳过**。否则：

```bash
cp /你的前端项目路径/certs/local.crt /usr/local/nginx/cert/
cp /你的前端项目路径/certs/local.key /usr/local/nginx/cert/
```

---

## 五、放前端打包产物

```bash
cp -a /你的前端项目路径/dist/. /usr/local/nginx/html/dxxkxt/
```

---

## 六、拉取 nginx 镜像

```bash
docker pull nginx
```

---

## 七、启动容器

```bash
docker rm -f dxxkxtNginx 2>/dev/null

docker run -d --restart=always --name dxxkxtNginx \
-p 8080:81 -p 8443:444 \
-v /usr/local/nginx/cert:/etc/nginx/cert \
-v /usr/local/nginx/conf/nginx.conf:/etc/nginx/nginx.conf:ro \
-v /usr/local/nginx/conf/dxxkxt.conf:/etc/nginx/conf.d/dxxkxt.conf:ro \
-v /usr/local/nginx/html:/usr/share/nginx/html \
-v /usr/local/nginx/log:/var/log/nginx \
nginx
```

说明：
- `-p 8080:81`：HTTP 访问端口，容器内监听 81，自动跳转到 HTTPS
- `-p 8443:444`：HTTPS 访问端口，容器内监听 444
- `-v /usr/local/nginx/html:/usr/share/nginx/html`：挂载整个 html 目录，容器内 `/usr/share/nginx/html/dxxkxt` 对应宿主机 `/usr/local/nginx/html/dxxkxt`，与 `root` 一致
- 只挂 `dxxkxt.conf`，不挂 `default.conf`；镜像自带的默认 `default.conf` 监听 80，与你的 81/444 不冲突
- `:ro` 只读挂载配置

> 如果希望两个站点放在**同一个 Nginx 容器**里（而不是两个容器），则不需要新建容器，直接把 `dxxkxt.conf` 放进已运行容器的 `conf.d` 并追加端口映射即可。但两个独立容器更简单、互不影响，推荐保持上面做法。

---

## 八、验证

```bash
# 1. 容器在跑
docker ps | grep dxxkxtNginx

# 2. 配置语法正确
docker exec -it dxxkxtNginx nginx -t

# 3. 容器内能看到前端文件
docker exec -it dxxkxtNginx ls /usr/share/nginx/html/dxxkxt

# 4. 容器内能读到证书
docker exec -it dxxkxtNginx ls /etc/nginx/cert
```

访问：

- HTTPS：`https://172.20.10.7:8443/`
- HTTP 会自动跳到 HTTPS：`http://172.20.10.7:8080/`

浏览器提示自签证书不受信任，点"高级" → "继续前往"即可。

---

## 九、更新前端（以后每次重新打包后）

```bash
rm -rf /usr/local/nginx/html/dxxkxt/*
cp -a /你的前端项目路径/dist/. /usr/local/nginx/html/dxxkxt/
```

不用重启容器，挂载是实时的，刷新页面即可。

---

## 十、常用排查命令

```bash
docker logs dxxkxtNginx                              # 看容器日志
docker exec -it dxxkxtNginx cat /var/log/nginx/error.log   # 看 Nginx 错误日志
docker exec -it dxxkxtNginx nginx -s reload          # 改完配置后重载
tail -f /usr/local/nginx/log/error.log               # 宿主机看错误日志
```

---

## 关键点回顾

| 坑                | 原因                                         | 解决                                                         |
| ----------------- | -------------------------------------------- | ------------------------------------------------------------ |
| 端口对不上        | `listen 81/444` 但映射写成 `8080:8080/8443:8443` | 映射必须 `-p 8080:81 -p 8443:444`                          |
| 跳转端口错        | `return 301 https://$host$request_uri` 没带端口 | 写 `https://$host:8443$request_uri`                       |
| 403 Forbidden     | `index.html` 在 `dist/` 里，不在 html 根目录 | `cp -a dist/. html/dxxkxt/`                                  |
| 刷新 404          | 缺 `try_files`                               | `try_files $uri $uri/ /index.html;`                          |
| 接口拿不到        | 反代协议/端口不对                            | 后端是 HTTP 用 `http://172.20.10.7:8090/`                    |
| HTTPS 起不来      | 证书没放或路径不对                           | 证书放到 `/usr/local/nginx/cert/`，配置里路径对应            |
| 80 端口冲突       | 同文件里两段 `listen 80`                     | 只保留 81 跳转 + 444 ssl，二选一                             |
| 多一层目录        | 挂载写成 `html/dxxkxt:/usr/share/nginx/html/` | 挂载整个 `html` 目录：`-v /usr/local/nginx/html:/usr/share/nginx/html` |
| 与 fjycxt 串站    | 两个容器 `server_name` 相同但端口也相同       | 端口不同（81/444 vs 80/443）即不冲突，无需改 `server_name`   |

---

按这个流程走，dxxkxt 从零到 HTTPS 跑通一遍就能复现。以后只需要重复第五步和第九步来更新前端。



# 启用http（dxxkxt）

改回 HTTP 很简单，**只改 `dxxkxt.conf`，不用动证书**。

---

## 一、改 `dxxkxt.conf`

```bash
vi /usr/local/nginx/conf/dxxkxt.conf
```

内容换成：

```nginx
server {
    listen       81;
    server_name  localhost;

    location / {
        root   /usr/share/nginx/html/dxxkxt;
        index  index.html index.htm;
        try_files $uri $uri/ /index.html;
    }

    location /api/ {
        proxy_pass http://172.20.10.7:8090/;
        proxy_ssl_verify off;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;
    }
}
```

注意：
- 只保留一个 `listen 81` 的 server 块。
- **不要**留 `listen 444 ssl` 和 `return 301`。
- `/api` 反代后端是 HTTP，所以 `proxy_pass http://172.20.10.7:8090/;`。

---

## 二、重建容器（端口映射改回 81）

```bash
docker rm -f dxxkxtNginx

docker run -d --restart=always --name dxxkxtNginx -p 8080:81 \
-v /usr/local/nginx/cert:/etc/nginx/cert \
-v /usr/local/nginx/conf/nginx.conf:/etc/nginx/nginx.conf:ro \
-v /usr/local/nginx/conf/dxxkxt.conf:/etc/nginx/conf.d/dxxkxt.conf:ro \
-v /usr/local/nginx/html:/usr/share/nginx/html \
-v /usr/local/nginx/log:/var/log/nginx \
nginx
```

> 只映射 `8080:81`，因为现在只监听 81。

---

## 三、验证

```bash
docker ps | grep dxxkxtNginx
docker exec -it dxxkxtNginx nginx -t
docker exec -it dxxkxtNginx ls /usr/share/nginx/html/dxxkxt
```

访问 `http://172.20.10.7:8080/`。

---

## 如果不想重建容器

如果你当初两个端口都映射了（`-p 8080:81 -p 8443:444`），那不用重建，只改 `dxxkxt.conf`，然后：

```bash
docker exec -it dxxkxtNginx nginx -t
docker exec -it dxxkxtNginx nginx -s reload
```

访问 `http://172.20.10.7:8080/` 就行。

---

## 总结

| 项目           | HTTPS 时                         | 改回 HTTP                      |
| -------------- | -------------------------------- | ------------------------------ |
| `dxxkxt.conf`  | 两个 server（81 跳转 + 444 ssl） | 一个 server（listen 81）       |
| 容器映射       | `-p 8080:81 -p 8443:444`         | `-p 8080:81`                   |
| 访问           | `https://172.20.10.7:8443/`      | `http://172.20.10.7:8080/`     |
| 证书           | 需要                             | 可以留着，不影响               |

改完 `dxxkxt.conf`，重建容器，访问 `http://172.20.10.7:8080/` 就回到 HTTP 了。