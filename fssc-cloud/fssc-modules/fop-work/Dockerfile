# 基础镜像
FROM g-ttsu8985-docker.pkg.coding.net/devops-admin/public-base/graalvm21-centos:v0.3
# author
MAINTAINER fssc
ARG JAR_FILE

# 创建目录
RUN mkdir -p /home/fssc
# 指定路径
WORKDIR /home/fssc
# 复制jar文件到路径
COPY ${JAR_FILE} /home/fssc/app.jar

ENV TZ=Asia/Shanghai
ENV LANG zh_CN.UTF-8
ENV JAVA_OPTS="\
-XX:+CrashOnOutOfMemoryError -XX:+HeapDumpOnOutOfMemoryError -XX:HeapDumpPath=/tmp/work-heapdump.hprof \
-Dfile.encoding=utf-8 \
-Dsun.jnu.encoding=utf-8 \
-Djava.security.egd=file:/dev/./urandom \
-server \
-XX:+UseContainerSupport \
-XX:MaxRAMPercentage=75.0 \
-Duser.timezone=GMT+8 \
--add-exports=java.base/sun.net.util=ALL-UNNAMED"

# 启动认证服务
#ENTRYPOINT ["java","-jar","ruoyi-auth.jar"]
ENTRYPOINT ["sh", "-c", "java ${JAVA_OPTS} -jar app.jar ${0} ${@}"]

# docker buildx build --build-arg JAR_FILE="./target/fssc-auth.jar" -t docker-devops.wilmar.cn/fssc/fssc-auth:1.0.0-SNAPSHOT --platform=linux/arm64,linux/amd64 . --push
