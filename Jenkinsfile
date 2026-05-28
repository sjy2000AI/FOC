pipeline {
    // 默认在 main/master,uat 二个分支上才触发
    agent {
        node {
            label 'dev_liunx_arm'
        }
    }
    environment {
        COMMIT_ID = sh(returnStdout: true, script: "git log -n 1 --pretty=format:'%h'").trim()
        COMMIT_MESSAGE = sh(returnStdout: true, script: "git log --pretty=format:“%s” ${COMMIT_ID} -1").trim()
        COMMITTER_NAME = sh(returnStdout: true, script: "git log --pretty=format:“%an” ${COMMIT_ID} -1").trim()
    }
    parameters {
        string(name: 'qiweiMachineUrl', defaultValue: 'https://qyapi.weixin.qq.com/cgi-bin/webhook/send?key=a65a7034-0672-4024-a16e-28a9476d0c51', description: '错误时接收通知企微机器人的地址')
        string(name: 'errToMail', defaultValue: 'penghaijun@cn.wilmar-intl.com', description: '错误时接收通知邮件地址')
        string(name: 'projectUrl', defaultValue: 'https://foc-uat.wilmar.cn/api/#target=out', description:
                '构建成功后直接打开测试的地址')
        string(name: 'projectName', defaultValue: '财务运营平台前端', description: '项目名称，用于提示')
        string(name: 'sitK8sCluster', defaultValue: '/opt/devops/k8s/config/wcstest1-awseks-c1.yaml', description:
                '测试集群的配置文件地址-是放在jenkins主机上的地址')
        string(name: 'uatK8sCluster', defaultValue: '/opt/devops/k8s/config/wcstest1-awseks-c1.yaml', description:
                '测试集群的配置文件地址-是放在jenkins主机上的地址')
    }
    triggers {
        // 每2分钟
        pollSCM('H/2 * * * *')
    }
    stages {
        // 编译 JAVA 代码
        stage('Build java && build image') {
            when {
                beforeAgent true
                anyOf {
                    branch 'master'; branch 'uat'
                }
                anyOf {
                    triggeredBy cause: "UserIdCause", detail: "admin"; triggeredBy cause: "UserIdCause", detail: "zhanliangliang"
                    changelog '.*yyds-fop-web.*'
                }
            }
            steps{
                sh "pwd"
                sh "yarn install --registry=https://registry.npmmirror.com"
                sh "yarn run build:prod"
                sh "pwd"
            }
        }

        // 上传 image
        stage('build image'){
            when {
                anyOf {
                    branch 'master'; branch 'uat'
                }
                anyOf {
                    triggeredBy cause: "UserIdCause", detail: "admin"; triggeredBy cause: "UserIdCause", detail: "zhanliangliang"
                    changelog '.*yyds-fop-web.*'
                }
            }
            steps{
                sh "docker build -t docker-devops.wilmar.cn/fssc/fssc-fop-web:1.1.42 ."
            }
        }

        stage('push image'){
            when {
                anyOf {
                    branch 'master'; branch 'uat'
                }
                anyOf {
                    triggeredBy cause: "UserIdCause", detail: "admin"; triggeredBy cause: "UserIdCause", detail: "zhanliangliang"
                    changelog '.*yyds-fop-web.*'
                }
            }
            steps{
                sh 'docker login --username freightEstimateweb --password Nex.2022 docker-devops.wilmar.cn'
                sh "docker push docker-devops.wilmar.cn/fssc/fssc-fop-web:1.1.42"
                sh 'docker logout docker-devops.wilmar.cn'
            }
        }

        // sit 和 uat才发k8s
        stage("发布到K8S-SIT") {
          when {
            branch 'master';
            anyOf {
              triggeredBy cause: "UserIdCause", detail: "admin"; triggeredBy cause: "UserIdCause", detail: "zhanliangliang"
              changelog '.*yyds-fop-web.*'
            }
          }
          steps {
            // 重启前端
            sh "kubectl rollout restart deployment fssc-fop-web -n fssc-sit --kubeconfig ${params.sitK8sCluster}"
            sh "pwd"
          }
        }
        stage("发布到K8S-UAT") {
            when {
                branch 'uat';
                anyOf {
                    triggeredBy cause: "UserIdCause", detail: "admin"; triggeredBy cause: "UserIdCause", detail: "zhanliangliang"
                    changelog '.*yyds-fop-web.*'
                }
            }
            steps {
                // 重启前端
                sh "kubectl rollout restart deployment fssc-fop-web -n fssc-uat --kubeconfig ${params.sitK8sCluster}"
                sh "pwd"
            }
        }


         stage("发布构建成功通知") {
             when {
                 anyOf {
                     branch 'master'; branch 'uat'
                 }
                 anyOf {
                     triggeredBy cause: "UserIdCause", detail: "admin"; triggeredBy cause: "UserIdCause", detail: "zhanliangliang"
                     changelog '.*yyds-fop-web.*'
                 }
             }
             steps {
                 sh """
                    curl '${params.qiweiMachineUrl}' \
                       -H 'Content-`Type: application/json' \
                       -d '
                       {
                            "msgtype": "markdown",
                            "markdown": {
                                "content": "<font color='green'>**发布构建成功**</font>\n
                                 >更新内容: ${env.COMMIT_MESSAGE}
                                 >项目: ${params.projectName}
                                 >构建: ${currentBuild.fullDisplayName}
                                 >分支: **${env.BRANCH_NAME}**
                                 >提交者: ${env.COMMITTER_NAME}
                                 >COMMIT_ID: ${env.COMMIT_ID}
                                 >构建耗时: ${currentBuild.durationString}
                                 >TAG: ${env.TAG_NAME}
                                 >构建服务器: ${env.NODE_NAME}
                                 >测试地址: [点击开始测试](${params.projectUrl})
                                "
                            }
                       }'
                    """
             }
         }
        // 清理 image
        stage('Clean Image') {
            when {
                anyOf {
                    branch 'master'; branch 'uat'
                }
                anyOf {
                    changelog '.*yyds-fop-web.*'
                    triggeredBy cause: "UserIdCause", detail: "admin"; triggeredBy cause: "UserIdCause", detail: "zhanliangliang"
                }
            }
            steps {
                sh "docker image prune -f"
            }
        }
    }
    post {
        // 失败提示
        failure {
            sh """
                curl '${params.qiweiMachineUrl}' \
                   -H 'Content-Type: application/json' \
                   -d '
                   {
                        "msgtype": "markdown",
                        "markdown": {
                            "content": "<font color='warning'>**Jenkins 自动构建失败**</font>:\n
                            > 更新内容: ${env.COMMIT_MESSAGE}
                            > 项目： ${params.projectName}
                            > 分支: **${env.BRANCH_NAME}**
                            > 构建耗时: ${currentBuild.durationString}
                            > 构建： ${currentBuild.fullDisplayName}
                            > 构建服务器: ${env.NODE_NAME}
                            > 明细：[请点我](${env.BUILD_URL}#target=out)"
                        }
                   }'
                """
            mail to: "${params.errToMail}",
                    subject: "发布构建失败: ${currentBuild.fullDisplayName}",
                    body: "Something is wrong with ${env.BUILD_URL}"
        }
    }
}
