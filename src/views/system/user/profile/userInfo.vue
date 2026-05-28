<template>
    <el-form ref="form" :model="user" :rules="rules" label-width="100px">
        <el-descriptions title="我的档案">
        </el-descriptions>
        <el-row :gutter="2">
            <el-col :span="8">
<!--                <el-card >-->
<!--                    <div>-->
<!--                        <img src="https://shadow.elemecdn.com/app/element/hamburger.9cf7b091-55e9-11e9-a976-7f4d0b07eef6.png" class="image" style="width: 70px;">-->
<!--                        <span class="bold" style="margin-left: 30px;">用户名</span>-->
<!--                        <span style="margin-left: 15px;">{{ user.userName }}</span>-->
<!--                    </div>-->
<!--                </el-card>-->
                <el-form-item label="域账号" prop="userName">
                    <div >{{ user.userName }}</div>
                </el-form-item>
            </el-col>
            <el-col :span="8">
                <el-form-item label="员工号" prop="userName">
                    <div >{{ user.userCode }}</div>
                </el-form-item>
            </el-col>
        </el-row>
        <el-row :gutter="2">
            <el-col :span="8">
                <el-form-item label="经理" prop="managerName">
                    <div >{{ user.managerName }}</div>
                </el-form-item>
            </el-col>
            <el-col :span="8">
                <el-form-item label="直接上级" prop="directBossName">
                    <div >{{ user.directBossName }}</div>
                </el-form-item>
            </el-col>
            <el-col :span="8">
                <el-form-item label="指导人" prop="mentorName">
                    <div >{{ user.mentorName }}</div>
                </el-form-item>
            </el-col>
        </el-row>
        <el-row :gutter="2">
            <el-col :span="8">
                <el-form-item label="入职公司日期" prop="entryDay">
                    <el-date-picker
                            v-model="user.entryDay"
                            type="date"
                            format="YYYY-MM-DD "
                            value-format="YYYY-MM-DD HH:mm:ss"
                            style="width: 180px"
                            placeholder="选择日期">
                    </el-date-picker>
                </el-form-item>
            </el-col>
            <el-col :span="8">
                <el-form-item label="入职集团日期" prop="entryDayGroup">
                    <el-date-picker
                            v-model="user.entryDayGroup"
                            type="date"
                            format="YYYY-MM-DD "
                            value-format="YYYY-MM-DD HH:mm:ss"
                            style="width: 180px"
                            placeholder="选择日期">
                    </el-date-picker>
                </el-form-item>
            </el-col>
            <el-col :span="8">
                <el-form-item label="合同起始日期" prop="contractDay">
                    <el-date-picker
                            v-model="user.contractDay"
                            type="date"
                            format="YYYY-MM-DD "
                            value-format="YYYY-MM-DD HH:mm:ss"
                            style="width: 180px"
                            placeholder="选择日期">
                    </el-date-picker>
                </el-form-item>
            </el-col>
            <el-col :span="8">
                <el-form-item label="转正日期" prop="convertionDay">
                    <el-date-picker
                            v-model="user.convertionDay"
                            type="date"
                            format="YYYY-MM-DD "
                            value-format="YYYY-MM-DD HH:mm:ss"
                            style="width: 180px"
                            placeholder="选择日期">
                    </el-date-picker>
                </el-form-item>
            </el-col>
            <el-col :span="8">
                <el-form-item label="姓名" prop="nickName">
                    <el-input v-model="user.nickName" length="30" style="width: 180px;"/>
                </el-form-item>
            </el-col>
            <el-col :span="8">
                <el-form-item label="性别">
                    <el-radio-group v-model="user.sex">
                        <el-radio label="0">男</el-radio>
                        <el-radio label="1">女</el-radio>
                    </el-radio-group>
                </el-form-item>
            </el-col>
            <el-col :span="8">
                <el-form-item label="生日" prop="birthday">
                    <el-date-picker
                            v-model="user.birthday"
                            ty
                            format="YYYY-MM-DD "
                            value-format="YYYY-MM-DD HH:mm:ss"
                            style="width: 180px"
                            placeholder="选择日期">
                    </el-date-picker>
                </el-form-item>
            </el-col>
            <el-col :span="8">
                <el-form-item label="手机号码" prop="phonenumber">
                    <el-input v-model="user.phonenumber" maxlength="11" style="width: 180px;"/>
                </el-form-item>
            </el-col>
            <el-col :span="8">
                <el-form-item label="邮箱" prop="email">
                    <el-input v-model="user.email" maxlength="50" style="width: 180px;"/>
                </el-form-item>
            </el-col>
            <el-col :span="8">
                <el-form-item label="生日祝福">
                    <el-radio-group v-model="user.birthdayFlag">
                        <el-radio label="0">开启</el-radio>
                        <el-radio label="1">关闭</el-radio>
                    </el-radio-group>
                </el-form-item>
            </el-col>
            <el-col :span="8">
                <el-form-item label="入职周年祝福">
                    <el-radio-group v-model="user.entryFlag">
                        <el-radio label="0">开启</el-radio>
                        <el-radio label="1">关闭</el-radio>
                    </el-radio-group>
                </el-form-item>
            </el-col>
        </el-row>
<!--        <el-row>-->
<!--            <el-form-item label="电子档案" >-->
<!--                <el-button type="primary" icon="Connection" @click="handlefile">附件</el-button>-->
<!--            </el-form-item>-->
<!--        </el-row>-->
        <el-row :gutter="2" type="flex" justify="end">
            <el-form-item>
                <el-button type="primary" @click="submit">保存</el-button>
                <el-button type="danger" @click="close">关闭</el-button>
            </el-form-item>
        </el-row>


    </el-form>

    <el-dialog v-model="dialogVisible" title="附件清单" width="900px" >

        <el-row>
            <el-descriptions title="当前附件">
            </el-descriptions>
            <el-table
                    :data="tableData"
                    style="width: 100%"
                    border
                    :header-cell-style="{ textAlign: 'center' }"
                    :cell-style="{ textAlign: 'center' }">
                <el-table-column
                        prop="type"
                        label="类型"
                        width="100">
                </el-table-column>
                <el-table-column
                        label="文件名"
                        width="350">
                    <template #default="scope">
                        {{scope.row.filename}}
                    </template>
                </el-table-column>
                <el-table-column
                        prop="createTime"
                        label="创建时间"
                        width="170">
                </el-table-column>
                <el-table-column
                        prop="createBy"
                        label="创建人">
                </el-table-column>
                <el-table-column
                        label="操作"
                        width="180">
                    <template #default="scope">
                        <el-button type="success" @click="filedownloads(scope.row)">下载</el-button>
                        <el-button type="primary" @click="viewPdfs(scope.row)">预览</el-button>
                    </template>
                </el-table-column>
            </el-table>
        </el-row>
        <el-divider ></el-divider>
        <el-row>
            <el-descriptions title="附件上传">
            </el-descriptions>
        </el-row>
        <el-row>
            <el-form-item label="附件类型">
                <el-select v-model="value" placeholder="请选择分类" clearable >
                    <el-option
                            v-for="item in options"
                            :key="item.value"
                            :label="item.label"
                            :value="item.value">
                    </el-option>
                </el-select>
            </el-form-item>
            <el-upload
                    ref="uploadRef"
                    drag
                    class="upload-file"
                    multiple
                    action="/prod-api/file/aws-s3/foc-upload"
                    :on-success="handleSuccess"
                    :on-remove="handleRemove"
                    :headers="headers"
                    :file-list="fileList"
            >
                <div class="el-upload__text">将文件拖到此处，或<em>点击上传</em></div>
            </el-upload>
        </el-row>
        <template #footer>
        <span class="dialog-footer">
          <el-button type="primary" @click="onSub">确定</el-button>
            <el-button type="primary" @click="end">取消</el-button>
        </span>
        </template>

    </el-dialog>
    <el-dialog class="iframe-container" v-model="showPdf" style="width: 1000px;">
        <!--(1)image-->
        <image-preview
                height="500px;" :src="viewPdf" v-if="viewPdf.includes('.png')||viewPdf.includes('.jpg')||viewPdf.includes('.jpeg')"
        />
        <!--(2)pdf-->
        <iframe width="100%" :src="viewPdf" height="500px" v-else-if="viewPdf.includes('.pdf')"></iframe>
    </el-dialog>
</template>

<script>
import {updateUserProfile, fileSave,getMyFiles,deletes,filedownload,getMark} from "@//api/system/user";

import {getToken} from "@//utils/auth";
import {ref} from "vue";
import {getFileUrl} from "@//file/awsFile";
export default {
    props: {
        user: {
            type: Object
        }
    },
    data() {
        return {
            old_mark:'',
            new_mark:'',
            total_mark:'',
            viewPdf :'',
            options: [{
                value: '身份证',
                label: '身份证'
            }, {
                value: '毕业证',
                label: '毕业证'
            }, {
                value: '学位证',
                label: '学位证'
            }, {
                value: '职业资格证',
                label: '职业资格证'
            }],
            value: '',
            status: '',
            fileList: [],
            tableData: [],
            headers :{ Authorization: 'Bearer ' + getToken() },
            dialogVisible:false,
            showPdf:false,
            // 表单校验
            rules: {
                nickName: [
                    { required: true, message: "用户昵称不能为空", trigger: "blur" }
                ],
                email: [
                    { required: true, message: "邮箱地址不能为空", trigger: "blur" },
                    {
                        type: "email",
                        message: "请输入正确的邮箱地址",
                        trigger: ["blur", "change"]
                    }
                ],
                phonenumber: [
                    { required: true, message: "手机号码不能为空", trigger: "blur" },
                    {
                        pattern: /^1[3|4|5|6|7|8|9][0-9]\d{8}$/,
                        message: "请输入正确的手机号码",
                        trigger: "blur"
                    }
                ]
            }
        };
    },
    created() {
        getMark().then(r => {
            if(r.data[0]==null){
                this.old_mark='0'
                this.new_mark='0'
                this.total_mark='0'
            }else{
                this.old_mark=r.data[0].old_mark
                this.new_mark=r.data[0].new_mark
                this.total_mark=r.data[0].total_mark
            }

        })
    },
    methods: {
        getFiles() {
            getMyFiles().then(r => {
                for (let i = 0; i < r.data.length; i++) {
                    const url = JSON.parse(r.data[i].url)
                    r.data[i].filename = url.name
                }
                this.tableData = r.data
                console.log(this.tableData)
            })
        },
        submit() {
            this.$refs["form"].validate(valid => {
                if (valid) {
                    updateUserProfile(this.user).then(response => {
                        this.$modal.msgSuccess("修改成功");
                    });
                }
            });
        },
        close() {
            this.$tab.closePage();
        },
        end(){
            this.dialogVisible = false
        },
        handlefile(){
            this.dialogVisible =true;
            this.value=null;
            this.fileList=[];
            this.getFiles()
        },
        handleRemove(file, fileList) {
            this.fileList =  fileList
        },
        handleSuccess(response){
            var file = response.data[0];
            if (file) {
                file.name = file.fileName;
                this.fileList.push(file);
                console.log(this.fileList);
            }
        },
        viewPdfs(data) {
        this.viewPdf = ''
        var uri = (JSON).parse(data.url)
            getFileUrl({fileKey:uri.fileKey}).then(r => {
                this.viewPdf = r.data
                if( this.viewPdf.includes('.png')||this.viewPdf.includes('.jpg')||this.viewPdf.includes('.jpeg')||this.viewPdf.includes('.pdf')){
                    console.log(r.data)
                    this.showPdf=true
                }else{
                    this.showPdf=false
                    this.$notify({
                        message: '该类型附件不支持预览',
                    });
                }
            })
    },
        onSub() {
            console.log(this.fileList)
            const files = this.fileList
            if (files.length==0) {
                alert("没有文件请选择")
            }else {
                const data = []
                for (let i = 0; i < files.length; i++) {
                    data.push({
                        type: this.value,
                        url: JSON.stringify(files[i]),
                    })
                }
                fileSave(data).then(r => {
                    this.dialogVisible = false
                    this.$modal.msgSuccess("操作成功")
                })
            }

        },
        del(id) {
            if (confirm('你确定要删除这个文件吗？')) {
                deletes(id).then(r => {
                    this.getFiles();
                }).catch(error => {
                    // 捕获并处理可能出现的错误
                    console.error('删除文件时发生错误:', error);
                });
            } else {
            }
        },
        filedownloads(f) {
            const data = (JSON).parse(f.url)
            // console.log(data)
            filedownload(data).then((response) => {
                const url = window.URL.createObjectURL(new Blob([response]))
                const link = document.createElement('a')
                link.href = url
                link.setAttribute('download', f.createBy +"-"+f.type+"-"+data.name)
                document.body.appendChild(link)
                link.click()
            })
        },
    }
};
</script>
<style>
.el-upload-dragger {
    width: 850px;
    height: 10px;
}
.bold {
    font-weight: bold;
}
.image {
    float: left;
    border-radius: 50%;
    padding: 3px;
    margin-bottom: 10px;
}

</style>

