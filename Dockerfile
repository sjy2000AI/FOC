# 基础镜像
FROM g-ttsu8985-docker.pkg.coding.net/devops-admin/public-base/nginx:1.27.1

# author
MAINTAINER fssc


# 创建目录
RUN mkdir -p /home/fssc/projects/fssc-ui
# 指定路径
WORKDIR /home/fssc/projects/fssc-ui
# 复制conf文件到路径
COPY ./nginx.conf /etc/nginx/nginx.conf
# 复制html文件到路径
COPY ./dist /home/fssc/projects/fssc-ui


RUN chmod -R 777 /home/fssc/projects/fssc-ui

# # 暴露端口
EXPOSE 80

# docker buildx build -t docker-devops.wilmar.cn/fssc/fssc-fop-web:1.0.0-SNAPSHOT --platform=linux/arm64,linux/amd64 . --push
