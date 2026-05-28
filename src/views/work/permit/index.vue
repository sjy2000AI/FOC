<template xmlns:el-col="http://www.w3.org/1999/html">
    <div class="app-container">
        <el-form
                :model="queryParams"
                ref="queryRef"
                :inline="true"
                v-show="showSearch"
                label-width="68px"
                class="el-item-width"
        >
            <!-- <el-form-item label="部门" prop="deptId">
              <el-tree-select
                v-model="queryParams.deptId"
                :data="deptOptions"
                :props="{ value: 'id', label: 'label', children: 'children' }"
                value-key="id"
                placeholder="请选择归属部门"
                check-strictly clearable
              />
            </el-form-item> -->
            <el-row >
                <el-col :span="8" style="margin-right: 10px;">
                    <el-form-item label="员工" prop="userCode" style="width: 100%;">
                        <vxe-select v-model="queryParams.userCode" placeholder="请选择" filterable transfer style="width: 500px;">
                            <vxe-option
                                    v-for="(item, index) in userList"
                                    :key="index"
                                    :label="
                item.nickName + (item.myCompany?('   ' + item.myCompany):'')
                  + (item.myTeam?('   ' + item.myTeam):'')
                  + (item.userCode!=='-'?('   ' + item.userCode):'')
              "
                                    :value="item.userCode"
                            >
                                <span style="width: 50px; " class="text-ellipsis">{{ item.nickName }}</span>
                                <span style="margin-left: 10px; color: var(--el-text-color-secondary); width: 300px;" class="text-ellipsis">
                  {{
                                    (item.myCompany ? item.myCompany : '') +
                                    (item.myTeam ? ('-'+item.myTeam) : '')
                                    }}</span>
                                <span style="margin-left: 10px; color: var(--el-text-color-secondary); min-width: 50px;" class="text-ellipsis">{{
                                    item.userCode
                                    }}</span>
                            </vxe-option>
                        </vxe-select>
                    </el-form-item>
                </el-col>
                <el-col :span="8">
                    <el-form-item>
                        <el-button type="primary" icon="Search" @click="handleQuery">搜索</el-button>
                        <el-button icon="Refresh" @click="resetQuery">重置</el-button>
                    </el-form-item>
                </el-col>
            </el-row>

        </el-form>

        <el-row :gutter="10" class="mb8">
            <el-col :span="1.5">
                <el-button
                        type="primary"
                        plain
                        icon="Plus"
                        @click="handleAdd"
                        v-hasPermi="['work:permit:add']"
                >新增</el-button
                >
            </el-col>
            <el-col :span="1.5">
                <el-button
                        type="danger"
                        plain
                        icon="Delete"
                        :disabled="multiple"
                        @click="handleDelete"
                        v-hasPermi="['work:permit:remove']"
                >删除</el-button>
            </el-col>
                  <el-col :span="1.5">
                    <el-button
                      type="info"
                      plain
                      icon="Upload"
                      @click="handleImport"
                      v-hasPermi="['work:permit:import']"
                    >导入</el-button
                    >
                  </el-col>
            <el-col :span="1.5">
                <el-button
                        type="warning"
                        plain
                        icon="Download"
                        @click="handleExport"
                        v-hasPermi="['work:permit:export']"
                >导出</el-button
                >
            </el-col>
            <right-toolbar v-model:showSearch="showSearch" @queryTable="getList"></right-toolbar>
        </el-row>

        <el-table
                v-loading="loading"
                :height="tableHeight"
                border
                :data="permitList"
                @selection-change="handleSelectionChange"
                ref="tableRef"
                highlight-current-row
        >
            <el-table-column type="selection" width="55" align="center" show-overflow-tooltip/>
            <el-table-column label="部门" align="center" prop="deptName" min-width="100" show-overflow-tooltip/>
            <el-table-column label="组别" align="center" prop="myTeam" min-width="100" show-overflow-tooltip/>
            <el-table-column label="员工ID" align="center" prop="userCode" min-width="100" show-overflow-tooltip/>
            <el-table-column label="员工姓名" align="center" prop="nickName" min-width="100" show-overflow-tooltip/>
            <el-table-column label="办公电话" align="center" prop="tel" min-width="100" show-overflow-tooltip/>
            <el-table-column label="主岗" align="center" prop="zhuList" width="100" show-overflow-tooltip>
                <template #default="scope">
                    <span v-if="!(scope.row.zhuList) || scope.row.zhuList.length === 0">-</span>
                    <el-popover
                            v-else
                            placement="bottom"
                            :width="400"
                            trigger="hover"
                    >
                        <template #reference>
                            <el-button type="primary" size="small" class="m-2" text>查看</el-button>
                        </template>
                        <div>
                            <el-tag class="post-tag" v-for="item in scope.row.zhuList" @click="handleRowClick(scope.row)">{{ item.postName }}</el-tag>
                        </div>
                    </el-popover>
                </template>
            </el-table-column>
            <el-table-column label="跨岗(部门内)" align="center" prop="kuaList" width="100" show-overflow-tooltip>
                <template #default="scope">
                    <span v-if="!(scope.row.kuaList) || scope.row.kuaList.length === 0">-</span>
                    <el-popover
                            v-else
                            placement="bottom"
                            :width="400"
                            trigger="hover"
                    >
                        <template #reference>
                            <el-button type="primary" size="small" class="m-2" text>查看</el-button>
                        </template>
                        <div>
                            <el-tag class="post-tag" v-for="item in scope.row.kuaList" @click="handleRowClick(scope.row)">{{ item.postName }}</el-tag>
                        </div>
                    </el-popover>
                </template>
            </el-table-column>
            <el-table-column label="兼岗(跨部门)" align="center" prop="jianList" width="100" show-overflow-tooltip>
                <template #default="scope">
                    <span v-if="!(scope.row.jianList) || scope.row.jianList.length === 0">-</span>
                    <el-popover
                            v-else
                            placement="bottom"
                            :width="400"
                            trigger="hover"
                    >
                        <template #reference>
                            <el-button type="primary" size="small" class="m-2" text>查看</el-button>
                        </template>
                        <div>
                            <el-tag class="post-tag" v-for="item in scope.row.jianList" @click="handleRowClick(scope.row)">{{ item.postName }}</el-tag>
                        </div>
                    </el-popover>
                    <!--            <el-tag class="post-tag" v-for="item in scope.row.jianList" :key="item">{{ item.postDesc }}</el-tag>-->
                </template>
            </el-table-column>
            <el-table-column label="创建人" align="center" prop="createBy" show-overflow-tooltip/>
            <el-table-column label="创建时间" align="center" prop="createTime" width="180" show-overflow-tooltip/>
            <el-table-column label="操作" align="center" width="150" fixed="right">
                <template #default="scope">
                    <el-button type="success" size="small" @click="handleRowClick(scope.row)" plain>编辑岗位</el-button>
                </template>
            </el-table-column>
        </el-table>

        <pagination
                v-show="total > 0"
                :total="total"
                v-model:page="queryParams.pageNum"
                v-model:limit="queryParams.pageSize"
                @pagination="getList"
        />

        <!-- 添加或修改岗位权限对话框 -->
        <vxe-modal :title="title" v-model="open" width="700" min-width="700" resize destroy-on-close>
          <el-form label-position="right" label-width="120px">
            <el-form-item label="选择用户" prop="currentSelectedUser">
              <el-select v-model="currentSelectedUser" placeholder="请选择" filterable style="width: 500px;">
                <el-option
                        v-for="(item, index) in userList"
                        :key="index"
                        :label="
                  item.nickName + (item.myCompany?('   ' + item.myCompany):'')
                    + (item.myTeam?('   ' + item.myTeam):'')
                    + (item.userCode!=='-'?('   ' + item.userCode):'')
                "
                        :value="item.userCode"
                >
                  <el-row>
                    <el-col :span="3">
                      <span style="font-size: 13px">{{ item.nickName }}</span>
                    </el-col>
                    <el-col :span="16">
                                <span                                        style="
                        margin-left: 10px;
                        color: var(--el-text-color-secondary);
                        font-size: 13px;
                      "
                                >{{
                                    (item.myCompany ? item.myCompany : '') +
                                    (item.myTeam ? ('-'+item.myTeam) : '')
                                  }}</span>
                    </el-col>
                    <el-col :span="5">
                      <span style="color: var(--el-text-color-secondary); font-size: 13px">{{ item.userCode }}</span>
                    </el-col>
                  </el-row>
                </el-option>
              </el-select>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="addUserPermit">确 定</el-button>
              <el-button @click="cancel">取 消</el-button>
            </el-form-item>
          </el-form>
        </vxe-modal>

        <el-drawer size="50%" v-model="showPostSet" append-to-body destroy-on-close @closed="getList">
            <template #header>
                <div class="card-header">
                    <span class="f-w">岗位设置</span>
                    <el-descriptions :column="2" border style="margin-right: 50px">
                        <el-descriptions-item label="员工ID">{{ curId }}</el-descriptions-item>
                        <el-descriptions-item label="员工姓名">{{ curName }}</el-descriptions-item>
                    </el-descriptions>
                </div>
            </template>
            <el-card class="post-card" style="margin-top: 30px;">
                <template #header>
                    <div class="card-header">
                        <span class="f-w">基本权限信息</span>
                        <div style="display:flex; align-items:center; gap: 8px;">
                            <el-button
                                type="danger"
                                plain
                                :disabled="!basicSelectedIds.length"
                                icon="Delete"
                                @click="onBasicDeleteSelected"
                            >删除</el-button>
                            <el-button type="primary" plain icon="Plus" @click="onBasicAddRow">新增</el-button>
                            <el-button
                                type="success"
                                plain
                                :disabled="basicSaving"
                                icon="Select"
                                @click="onBasicSaveAll"
                            >保存</el-button>
                            <el-button
                                type="danger"
                                plain
                                icon="Edit"
                                @click="basicEditInvalidOnly = !basicEditInvalidOnly"
                            >编辑失效日期</el-button>
                        </div>
                    </div>
                </template>

                <el-table
                    v-loading="basicLoading"
                    :data="basicPermitList"
                    size="small"
                    border
                    @selection-change="onBasicSelectionChange"
                >
                    <el-table-column type="selection" width="55" align="center" />
                    <el-table-column label="岗位类型" align="center" min-width="90">
                        <template #default="scope">
                            <el-select v-model="scope.row.postCode" placeholder="请选择" size="small" style="width: 100%;">
                                <el-option v-for="opt in basicPostTypeOptions" :key="opt.value" :label="opt.label" :value="opt.value" />
                            </el-select>
                        </template>
                    </el-table-column>
                    <el-table-column label="单据类型" align="center" min-width="140">
                        <template #default="scope">
<!--                            <el-input v-model="scope.row.billType" size="small" placeholder="请输入" />-->
                          <el-select
                                  v-model="scope.row.billType"
                                  placeholder="请选择"
                                  filterable
                                  transfer
                                  clearable
                          >
                            <el-option
                                    v-for="(item, index) in mDataList"
                                    :key="index"
                                    :label="item.documentTypeDesc + '  ' + item.documentTypeCode"
                                    :value="item.documentTypeCode"
                            >
                              <el-row>
                                <el-col :span="16">
                                  <span style="font-size: 13px">{{ item.documentTypeDesc }}</span></el-col
                                >
                                <el-col :span="8"
                                ><span style="color: var(--el-text-color-secondary); font-size: 13px">{{
                                    item.documentTypeCode
                                  }}</span></el-col
                                >
                              </el-row>
                            </el-option>
                          </el-select>
                        </template>
                    </el-table-column>
                    <el-table-column label="最近更新日期" align="center" min-width="130">
                        <template #default="scope">
                            <el-date-picker
                                v-model="scope.row.lastUpdateDate"
                                type="date"
                                size="small"
                                style="width: 100%;"
                                format="YYYY/M/D"
                                value-format="YYYY-MM-DD"
                                placeholder="选择日期"
                            />
                        </template>
                    </el-table-column>
                    <el-table-column label="成熟期计算启始日期" align="center" min-width="160">
                        <template #default="scope">
                            <el-date-picker
                                v-model="scope.row.maturityCalcStartDate"
                                type="date"
                                size="small"
                                style="width: 100%;"
                                format="YYYY/M/D"
                                value-format="YYYY-MM-DD"
                                placeholder="选择日期"
                            />
                        </template>
                    </el-table-column>
                    <el-table-column label="失效日期" align="center" min-width="130">
                        <template #default="scope">
                            <span v-if="basicEditInvalidOnly === false">{{ scope.row.invalidDate || '-' }}</span>
                            <el-date-picker
                                v-else
                                v-model="scope.row.invalidDate"
                                type="date"
                                size="small"
                                style="width: 100%;"
                                format="YYYY-M-D"
                                value-format="YYYY-MM-DD"
                                placeholder="选择日期"
                            />
                        </template>
                    </el-table-column>
                    <el-table-column label="操作" align="center" width="120" fixed="right">
                        <template #default="scope">
                            <el-button type="primary" size="small" text icon="Plus" @click="onBasicAddRow" />
                            <el-button type="danger" size="small" text icon="Minus" @click="onBasicDeleteRow(scope.row)" />
                        </template>
                    </el-table-column>
                </el-table>
            </el-card>

            <el-card style="margin-top: 10px;display: flex; justify-content: flex-end;">
                <el-button plain  type="info" icon="Switch"   @click="openJob"
                >移动岗位</el-button
                >
            </el-card>
            <!--主岗-->
            <el-card class="post-card" style="margin-top: 10px;">
                <template #header>
                    <div class="card-header">
                        <span class="f-w">主岗设置</span>
                        <vxe-select
                                multiple
                                :filter-method="customFilterMethod"
                                v-model="curZhuListCode"
                                placeholder="请选择岗位"
                                clearable
                                filterable
                                @change="getDataUsercodeZhu"
                                style="width: 360px;"
                        >
                            <template #header>
                                <vxe-checkbox
                                        v-model="checkAllZhu"
                                        @change="handleCheckAllZhu"
                                >
                                    选择所有
                                </vxe-checkbox>
                            </template>
                            <vxe-option
                                    v-for="item in descLi"
                                    :key="item.postId"
                                    :value="item.postDesc"
                                    :label="`${item.postDesc}-${item.postName}-${item.postPosition}`"
                            />
                        </vxe-select>
                        <el-button-group>
                            <el-button plain size="small" type="primary" icon="Plus" @click="onAddPosts('zhu')"
                            >增加</el-button
                            >
                            <el-button
                                    plain
                                    size="small"
                                    type="danger"
                                    icon="Delete"
                                    :disabled="zhuMultiple"
                                    @click="onZhuHandleDelete"
                            >删除</el-button
                            >
                            <el-button
                                    v-if="zhuXiu"
                                    plain
                                    size="small"
                                    type="warning"
                                    icon="Edit"
                                    @click="onZhuEdit"
                            >修改</el-button
                            >
                            <el-button
                                    v-if="!zhuXiu"
                                    plain
                                    size="small"
                                    type="warning"
                                    icon="Edit"
                                    @click="onZhuEdit"
                            >完成</el-button
                            >
                        </el-button-group>
                    </div>
                </template>
                <el-table
                        v-loading="loading"
                        :data="curZhuList"
                        size="small"
                        @selection-change="onZhuHandleSelectionChange"
                >
                    <el-table-column type="selection" width="55" align="center" />
                    <el-table-column label="岗位代码" align="center" prop="postDesc" />
                    <el-table-column label="岗位名称" align="center" prop="postName" />
                    <el-table-column label="岗位节点" align="center" prop="postPosition" />
                    <el-table-column label="岗位成熟度" align="center" prop="postMaturity">
                        <template #default="scope">
                            <dict-tag
                                    :options="documentrisk_maturity"
                                    :value="scope.row.postMaturity === '' ? null : scope.row.postMaturity"
                                    v-if="zhuDisable"
                            />
                            <el-select
                                    v-model="scope.row.postMaturity"
                                    placeholder="无"
                                    clearable
                                    size="small"
                                    v-if="!zhuDisable"
                            >
                                <el-option
                                        v-for="dict in documentrisk_maturity"
                                        :key="dict.value"
                                        :label="dict.label"
                                        :value="dict.value"
                                />
                            </el-select>
                        </template>
                    </el-table-column>
                </el-table>
            </el-card>
            <!--跨岗-->
            <el-card class="post-card">
                <template #header>
                    <div class="card-header">
                        <span class="f-w">跨岗设置</span>
                            <vxe-select
                                    multiple
                                    :filter-method="customFilterMethodKua"
                                    v-model="curKuaListCode"
                                    placeholder="请选择岗位"
                                    clearable
                                    filterable
                                    @change="getDataUsercodeKua"
                                    style="width: 360px;"
                            >
                                <template #header>
                                    <vxe-checkbox
                                            v-model="checkAllKua"
                                            @change="handleCheckAllKua"
                                    >
                                        选择所有
                                    </vxe-checkbox>
                                </template>
                                <vxe-option
                                        v-for="item in descLi"
                                        :key="item.postId"
                                        :value="item.postDesc"
                                        :label="`${item.postDesc}-${item.postName}-${item.postPosition}`"
                                />
                            </vxe-select>
                        <el-button-group>
                            <el-button plain size="small" type="primary" icon="Plus" @click="onAddPosts('kua')"
                            >增加</el-button
                            >
                            <el-button
                                    plain
                                    size="small"
                                    type="danger"
                                    icon="Delete"
                                    :disabled="kuaMultiple"
                                    @click="onKuaHandleDelete"
                            >删除</el-button
                            >
                            <el-button
                                    v-if="kuaXiu"
                                    plain
                                    size="small"
                                    type="warning"
                                    icon="Edit"
                                    @click="onKuaEdit"
                            >修改</el-button
                            >
                            <el-button
                                    v-if="!kuaXiu"
                                    plain
                                    size="small"
                                    type="warning"
                                    icon="Edit"
                                    @click="onKuaEdit"
                            >完成</el-button
                            >
                            <!--                        <el-button plain size="small" icon="Edit" @click="kua_show" >test</el-button>-->
                        </el-button-group>
                        <!--                    </el-popover>-->
                    </div>
                </template>
                <el-table
                        v-loading="loading"
                        :data="curKuaList"
                        size="small"
                        @selection-change="onKuaHandleSelectionChange"
                >
                    <el-table-column type="selection" width="55" align="center" />
                    <!--          <el-table-column label="岗位ID" align="center" prop="postId" />-->
                    <el-table-column label="岗位代码" align="center" prop="postDesc" />
                    <el-table-column label="岗位名称" align="center" prop="postName" />

                    <el-table-column label="岗位节点" align="center" prop="postPosition" />
                    <el-table-column label="岗位成熟度" align="center" prop="postMaturity">
                        <template #default="scope">
                            <dict-tag
                                    :options="documentrisk_maturity"
                                    :value="scope.row.postMaturity === '' ? null : scope.row.postMaturity"
                                    v-if="kuaDisable"
                            />
                            <el-select
                                    v-model="scope.row.postMaturity"
                                    placeholder="无"
                                    clearable
                                    size="small"
                                    v-if="!kuaDisable"
                            >
                                <el-option
                                        v-for="dict in documentrisk_maturity"
                                        :key="dict.value"
                                        :label="dict.label"
                                        :value="dict.value"
                                />
                            </el-select>
                        </template>
                    </el-table-column>
                </el-table>
            </el-card>
            <!--兼岗-->
            <el-card class="post-card">
                <template #header>
                    <div class="card-header">
                        <span class="f-w">兼岗设置</span>
                        <vxe-select
                                multiple
                                :filter-method="customFilterMethodJian"
                                v-model="curJianListCode"
                                placeholder="请选择岗位"
                                clearable
                                filterable
                                @change="getDataUsercodeJian"
                                style="width: 360px;"
                        >
                            <template #header>
                                <vxe-checkbox
                                        v-model="checkAllJian"
                                        @change="handleCheckAllJian"
                                >
                                    选择所有
                                </vxe-checkbox>
                            </template>
                            <vxe-option
                                    v-for="item in descLi"
                                    :key="item.postId"
                                    :value="item.postDesc"
                                    :label="`${item.postDesc}-${item.postName}-${item.postPosition}`"
                            />
                        </vxe-select>
                        <el-button-group>
                            <el-button plain size="small" type="primary" icon="Plus" @click="onAddPosts('jian')"
                            >增加</el-button
                            >
                            <el-button
                                    plain
                                    size="small"
                                    type="danger"
                                    icon="Delete"
                                    :disabled="jianMultiple"
                                    @click="onJianHandleDelete"
                            >删除</el-button
                            >
<!--                            <el-button plain size="small" type="success" icon="Select" @click="onJianSave"-->
<!--                            >保存</el-button-->
<!--                            >-->
                            <el-button
                                    v-if="jianXiu"
                                    plain
                                    size="small"
                                    type="warning"
                                    icon="Edit"
                                    @click="onJianEdit"
                            >修改</el-button
                            >
                            <el-button
                                    v-if="!jianXiu"
                                    plain
                                    size="small"
                                    type="warning"
                                    icon="Edit"
                                    @click="onJianEdit"
                            >完成</el-button
                            >
                            <!--                        <el-button plain size="small" icon="Edit" @click="jianShow" >test</el-button>-->
                        </el-button-group>
                        <!--                    </el-popover>-->
                    </div>
                </template>
                <el-table
                        v-loading="loading"
                        :data="curJianList"
                        size="small"
                        @selection-change="onJianHandleSelectionChange"
                >
                    <el-table-column type="selection" width="55" align="center" />
                    <!--          <el-table-column label="岗位ID" align="center" prop="postId" />-->
                    <el-table-column label="岗位代码" align="center" prop="postDesc" />
                    <el-table-column label="岗位名称" align="center" prop="postName" />
                    <el-table-column label="岗位节点" align="center" prop="postPosition" />
                    <el-table-column label="岗位成熟度" align="center" prop="postMaturity">
                        <template #default="scope">
                            <dict-tag
                                    :options="documentrisk_maturity"
                                    :value="scope.row.postMaturity === '' ? null : scope.row.postMaturity"
                                    v-if="jianDisable"
                            />
                            <el-select
                                    v-model="scope.row.postMaturity"
                                    placeholder="无"
                                    clearable
                                    size="small"
                                    v-if="!jianDisable"
                            >
                                <el-option
                                        v-for="dict in documentrisk_maturity"
                                        :key="dict.value"
                                        :label="dict.label"
                                        :value="dict.value"
                                />
                            </el-select>
                        </template>
                    </el-table-column>
                </el-table>
            </el-card>
        </el-drawer>

        <!-- 交换岗位对话框-->
        <el-dialog
                v-model="dialogVisible"
                title="主岗跨岗交换"
                width="1250"
                height="550"
        >
            <el-row justify="center" style="margin-top: -50px;">
                <el-descriptions :column="2" border >
                    <el-descriptions-item label="员工ID" width="150">{{ curId }}</el-descriptions-item>
                    <el-descriptions-item label="员工姓名" width="150">{{ curName }}</el-descriptions-item>
                </el-descriptions>
            </el-row>
            <el-row :gutter="10" type="flex" justify="center" align="middle" style="margin-top: 15px;">
                <el-col :span="10">
                    <h3>主岗</h3>
                    <el-table
                            v-loading="loading"
                            :data="curZhuList1"
                            height="500"
                            border
                            @selection-change="onZhuHandleSelectionChanges"
                    >
                        <el-table-column type="selection" width="55" align="center" />
                        <el-table-column label="岗位代码" align="center" prop="postDesc" />
                        <el-table-column label="岗位名称" align="center" prop="postName" />
                        <el-table-column label="岗位节点" align="center" prop="postPosition" />
                        <el-table-column label="岗位成熟度" align="center" prop="postMaturity">
                            <template #default="scope">
                                <dict-tag
                                        :options="documentrisk_maturity"
                                        :value="scope.row.postMaturity === '' ? null : scope.row.postMaturity"
                                />
                            </template>
                        </el-table-column>
                    </el-table>
                </el-col>
                <el-col :span="1.5" >
                    <vxe-button
                            status="primary"
                            icon="vxe-icon-arrow-right"
                            @click="moveToKua"
                            style="margin-left: 5px;"
                    ></vxe-button>
                    <vxe-button
                            status="primary"
                            icon="vxe-icon-arrow-left"
                            @click="moveToZhu"
                    ></vxe-button>
                </el-col>
                <el-col :span="10">
                    <h3>跨岗</h3>
                    <el-table
                            v-loading="loading"
                            :data="curKuaList1"
                            height="500"
                            border
                            @selection-change="onKuaHandleSelectionChanges"
                    >
                        <el-table-column type="selection" width="55" align="center" />
                        <el-table-column label="岗位代码" align="center" prop="postDesc" />
                        <el-table-column label="岗位名称" align="center" prop="postName" />
                        <el-table-column label="岗位节点" align="center" prop="postPosition" />
                        <el-table-column label="岗位成熟度" align="center" prop="postMaturity">
                            <template #default="scope">
                                <dict-tag
                                        :options="documentrisk_maturity"
                                        :value="scope.row.postMaturity === '' ? null : scope.row.postMaturity"
                                />
                            </template>
                        </el-table-column>
                    </el-table>
                </el-col>
            </el-row>
            <el-row style="margin-top: 20px" justify="center">
                <template #default>
                    <vxe-button type="submit" status="primary" content="提交"  @click="onClickSubmit" style="margin-left: 5px;"></vxe-button>
                    <vxe-button type="cancel" content="取消" @click="onCancel" ></vxe-button>
                </template>
            </el-row>
        </el-dialog>

        <!-- destroy-on-close：关闭dialog时强行销毁，确保下次打开时重新渲染上-->
        <el-dialog title="选择岗位" v-model="showSelectPost" destroy-on-close draggable append-to-body>

            <all-posts ref="allPostsRef" :cur-ids="allCurIds"></all-posts>
            <el-row type="flex" justify="end">
                <el-button type="primary" @click="onHandleAddPosts">保存</el-button>
            </el-row>
        </el-dialog>

        <!-- 导入对话框 -->
        <vxe-modal
                v-model="upload.open"
                :title="upload.title"
                width="500"
                height="330"
                destroy-on-close
        >
            <el-upload
                    ref="uploadRef"
                    :limit="1"
                    accept=".xlsx, .xls"
                    :headers="upload.headers"
                    :action="upload.url + '?updateSupport=' + upload.updateSupport"
                    :disabled="upload.isUploading"
                    :on-progress="handleFileUploadProgress"
                    :on-success="handleFileSuccess"
                    :auto-upload="false"
                    drag
            >
                <el-icon class="el-icon--upload">
                    <upload-filled />
                </el-icon>
                <div class="el-upload__text">将文件拖到此处，或<em>点击上传</em></div>
                <template #tip>
                    <div class="el-upload__tip text-center">
                        <span>仅允许导入xls、xlsx格式文件。</span>
                        <el-link
                                type="primary"
                                :underline="false"
                                style="font-size: 12px; vertical-align: baseline"
                                @click="importTemplate"
                        >下载模板
                        </el-link>
                    </div>
                </template>
            </el-upload>
            <el-row justify="end">
                <vxe-button status="primary" @click="submitFileForm">确 定</vxe-button>
                <vxe-button @click="upload.open = false">取 消</vxe-button>
            </el-row>
        </vxe-modal>
    </div>
</template>

<script setup name="Permit">
import {
    listPermit,
    getPermit,
    delPermit,
    addPermit,
    updatePermit,
    zhuSavePermit,
    zhuSavePermitXiu,
    zhuDelPermit,
    editPermit,
    getByUserCode,
    listBasicPermit,
    saveBasicPermit,
    saveBasicPermitBatch,
    delBasicPermit
} from '@//api/work/permit'
import AllPosts from './AllPosts.vue'
import { listALl } from '@//api/system/user'
import XEUtils from 'xe-utils'
import { onBeforeUnmount, onMounted, ref } from 'vue'
import { deptTreeSelect } from "@/api/system/user";
import { ElMessage } from 'element-plus'
import { getToken } from '@//utils/auth'
import {permitli} from "@//api/work/desc";
import { listAllWorkDocumenMdata } from '@//api/work/WorkDocumenMdata'

const { proxy } = getCurrentInstance()
const { documentrisk_maturity } = proxy.useDict('documentrisk_maturity')

const permitList = ref([])
const open = ref(false)
const loading = ref(true)
const showSearch = ref(true)
const ids = ref([])
const single = ref(true)
const multiple = ref(true)
const total = ref(0)
const title = ref('')
const showPostSet = ref(false)
const deptOptions = ref(undefined);
const dialogVisible = ref(false)
const descLi = ref(undefined)
const checkAllZhu = ref(false);
const checkAllKua = ref(false);
const checkAllJian = ref(false);
const filteredOptions = ref([]);
const filteredOptionsJian = ref([]);
const filteredOptionsKua = ref([]);
const mDataList = ref()
// =========================
// 基本权限信息（基础权限信息模块）
// =========================
const basicPermitList = ref([])
const basicLoading = ref(false)
const basicSaving = ref(false)
const basicEditInvalidOnly = ref(false)
const basicSelectedIds = ref([])
const basicPostTypeOptions = [
    { label: '主岗', value: '1' },
    { label: '跨岗', value: '2' },
    { label: '兼岗', value: '3' }
]

async function loadBasicPermitList() {
    if (!curId.value) {
        basicPermitList.value = []
        return
    }
    basicLoading.value = true
    try {
        const res = await listBasicPermit({ userCode: curId.value })
        basicPermitList.value = (res.data || []).map((i) => ({
            ...i
        }))
    } finally {
        basicLoading.value = false
    }
}

function onBasicSelectionChange(selection) {
    basicSelectedIds.value = selection.map((i) => i.id).filter(Boolean)
}

function onBasicAddRow() {
    if (!curId.value) {
        ElMessage({ message: '请先选择员工', type: 'warning' })
        return
    }
    basicPermitList.value.unshift({
        id: null,
        userCode: curId.value,
        postCode: '1',
        billType: '',
        firstGetDate: '',
        lastUpdateDate: '',
        maturityCalcStartDate: '',
        invalidDate: '2099-12-31'
    })
}

async function onBasicSaveRow(row) {
    if (!curId.value) return
    if (!row.postCode || !row.billType) {
        ElMessage({ message: '岗位类型、单据类型不能为空', type: 'warning' })
        return
    }
    basicSaving.value = true
    try {
        const payload = { ...row, userCode: curId.value }
        const res = await saveBasicPermit(payload)
        // 兼容后端返回 data / id
        const saved = res.data || {}
        if (saved.id) row.id = saved.id
        ElMessage({ message: '保存成功', type: 'success' })
        await loadBasicPermitList()
    } finally {
        basicSaving.value = false
    }
}

async function onBasicSaveAll() {
    if (!curId.value) return
    const payload = basicPermitList.value.map((r) => ({ ...r, userCode: curId.value }))
    basicSaving.value = true
    try {
        await saveBasicPermitBatch(payload)
        ElMessage({ message: '保存成功', type: 'success' })
        await loadBasicPermitList()
    } finally {
        basicSaving.value = false
    }
}

async function onBasicDeleteRow(row) {
    if (!row.id) {
        basicPermitList.value = basicPermitList.value.filter((i) => i !== row)
        return
    }
    await proxy.$modal.confirm('是否确认删除该条数据项？')
    await delBasicPermit(row.id)
    ElMessage({ message: '删除成功', type: 'success' })
    await loadBasicPermitList()
}

async function onBasicDeleteSelected() {
    if (!basicSelectedIds.value.length) return
    await proxy.$modal.confirm('是否确认删除选中的数据项？')
    for (const id of basicSelectedIds.value) {
        await delBasicPermit(id)
    }
    basicSelectedIds.value = []
    ElMessage({ message: '删除成功', type: 'success' })
    await loadBasicPermitList()
}

// 当前的主岗、跨岗、兼岗
const curZhuList = ref([])
const curZhuList1 = ref([])
const curKuaList = ref([])
const curKuaList1 = ref([])
const selectedZhu = ref([]);
const selectedKua = ref([]);
const curJianList = ref([])
const id = ref('')
const openJob = () => {
    curZhuList1.value = JSON.parse(JSON.stringify(curZhuList.value));
    curKuaList1.value = JSON.parse(JSON.stringify(curKuaList.value));
    dialogVisible.value = true
}


//主岗垮岗交换
const onZhuHandleSelectionChanges = (selected) => {
    selectedZhu.value = selected;
};

const onKuaHandleSelectionChanges = (selected) => {
    selectedKua.value = selected;
};
const moveToKua = () => {
    if (selectedZhu.value.length) {
        curKuaList1.value.push(...selectedZhu.value);
        curZhuList1.value = curZhuList1.value.filter(item => !selectedZhu.value.includes(item));
        selectedZhu.value = [];
    }
};

const moveToZhu = () => {
    if (selectedKua.value.length) {
        curZhuList1.value.push(...selectedKua.value);
        curKuaList1.value = curKuaList1.value.filter(item => !selectedKua.value.includes(item));
        selectedKua.value = [];
    }
};
const onCancel = () => {
    dialogVisible.value = false
}
const onClickSubmit = () => {
    const mergedList = [
        ...curZhuList1.value.map(item => ({
            postId: item.postId,
            postCode: 1,
            userCode: curId.value
        })),
        ...curKuaList1.value.map(item => ({
            postId: item.postId,
            postCode: 2,
            userCode: curId.value
        }))
    ];
    editPermit(mergedList).then(r=> {
        dialogVisible.value = false
        ElMessage({
            message: '提交成功',
            type: 'success',
        })
        loading.value = true
        listPermit(queryParams.value).then((response) => {
            permitList.value = response.rows
            total.value = response.total
            const result = response.rows.find(row => row.id === id.value);
            handleRowClick(result)
            loading.value = false
        })
    })
}

// 当前员工ID、员工姓名
const curId = ref()
const curName = ref()
// 是否展示选取岗位对话框
const showSelectPost = ref(false)
// 所有用户列表
const userList = ref()
//当前下拉框选中的用户
const currentSelectedUser = ref();

const data = reactive({
    form: {},
    queryParams: {
        pageNum: 1,
        pageSize: 10,
        userCode: null,
        deptId: null,
        myTeam: null,
        postCode: null,
        postId: null,
        postDesc: null,
        postPostion: null,
        postMaturity: null
    },
    rules: {}
})

const { queryParams, form, rules } = toRefs(data)

onMounted(() => {
    // 获取所有用户列表
    initAllUsers()
    initMDataList()
    getDeptTree()
})

/** 查询部门下拉树结构 */
function getDeptTree() {
    deptTreeSelect().then(response => {
        deptOptions.value = response.data;
    });
};

/** 查询岗位权限列表 */
function getList() {
    loading.value = true
    listPermit(queryParams.value).then((response) => {
        permitList.value = response.rows
        total.value = response.total
        loading.value = false
    })
}

// 取消按钮
function cancel() {
    open.value = false
    reset()
}

// 表单重置
function reset() {
    form.value = {
        id: null,
        userCode: null,
        deptId: null,
        myTeam: null,
        postCode: null,
        postId: null,
        postDesc: null,
        postPostion: null,
        postMaturity: null,
        createBy: null,
        createTime: null,
        updateBy: null,
        updateTime: null,
        remark: null,
        isDeleted: null
    }
    proxy.resetForm('permitRef')
}
/** 搜索按钮操作 */
function handleQuery() {
    queryParams.value.pageNum = 1
    getList()
}

/** 重置按钮操作 */
function resetQuery() {
    proxy.resetForm('queryRef')
    handleQuery()
}


// 多选框选中数据
function handleSelectionChange(selection) {
    ids.value = selection.map((item) => item.id)
    single.value = selection.length != 1
    multiple.value = !selection.length
}

/** 新增按钮操作 */
function handleAdd() {
    reset()
    //查询所有用户信息 供下拉列表使用
    // initAllUsers()
    currentSelectedUser.value = null
    open.value = true
    title.value = '添加人员'
}

/** 修改按钮操作 */
function handleUpdate(row) {
    reset()
    const _id = row.id || ids.value
    getPermit(_id).then((response) => {
        form.value = response.data
        open.value = true
        title.value = '修改岗位权限'
    })
}

/** 提交按钮 */
function submitForm() {
    proxy.$refs.permitRef.validate((valid) => {
        if (valid) {
            if (form.value.id != null) {
                updatePermit(form.value).then((response) => {
                    proxy.$modal.msgSuccess('修改成功')
                    open.value = false
                    getList()
                })
            } else {
                addPermit(form.value).then((response) => {
                    proxy.$modal.msgSuccess('新增成功')
                    open.value = false
                    getList()
                })
            }
        }
    })
}

/** 删除按钮操作 */
function handleDelete(row) {
    const _ids = row.id || ids.value
    proxy.$modal
            .confirm(`是否确认删除岗位权限编号为"${_ids}"的数据项？`)
            .then(function () {
                return delPermit(_ids)
            })
            .then(() => {
                getList()
                proxy.$modal.msgSuccess('删除成功')
            })
            .catch(() => {})
}

/** 导出按钮操作 */
function handleExport() {
    proxy.download(
            'work/permit/export',
            {
                ...queryParams.value
            },
            `岗位权限_${new Date().getTime()}.xlsx`
    )
}

function initAllUsers() {
    listALl().then((response) => {
        userList.value = response.data
    })
}

/** 点击数据行 */
        // 主岗、跨岗、兼岗的ids
const zhuCurIds = ref([])
const kuaCurIds = ref([])
const jianCurIds = ref([])
// 当前数据行
const currentRow = ref()
const curZhuListCode = ref([])
const curKuaListCode = ref([])
const curJianListCode = ref([])
const handleCheckAllZhu = (val) => {
    const filteredValues = filteredOptions.value.map((item) => item.value);
    if (val.value) {
        curZhuListCode.value = Array.from(new Set([...curZhuListCode.value, ...filteredValues]));
        getDataUsercodeZhu()
    } else {
        curZhuListCode.value = curZhuListCode.value.filter((value) => !filteredValues.includes(value));
        getDataUsercodeZhu()

    }
};

const handleCheckAllKua = (val) => {
    const filteredValues = filteredOptionsKua.value.map((item) => item.value);
    if (val.value) {
        curKuaListCode.value = Array.from(new Set([...curKuaListCode.value, ...filteredValues]));
        getDataUsercodeKua()
    } else {
        curKuaListCode.value = curKuaListCode.value.filter((value) => !filteredValues.includes(value));
        getDataUsercodeKua()

    }
};

const handleCheckAllJian = (val) => {
    const filteredValues = filteredOptionsJian.value.map((item) => item.value);
    if (val.value) {
        curJianListCode.value = Array.from(new Set([...curJianListCode.value, ...filteredValues]));
        getDataUsercodeJian()
    } else {
        curJianListCode.value = curJianListCode.value.filter((value) => !filteredValues.includes(value));
        getDataUsercodeJian()

    }
};

const customFilterMethod = ({ searchValue, option }) => {
    const itemLabel = `${option.label}`;
    const matches = itemLabel.toLowerCase().includes(searchValue.toLowerCase());
    if (matches) {
        const exists = filteredOptions.value.find((o) => o.value === option.value);
        if (!exists) {
            filteredOptions.value.push(option);
        }
    } else {
        filteredOptions.value = filteredOptions.value.filter((o) => o.value !== option.value);
    }
    return matches;
};

const customFilterMethodKua = ({ searchValue, option }) => {
    const itemLabel = `${option.label}`;
    const matches = itemLabel.toLowerCase().includes(searchValue.toLowerCase());
    if (matches) {
        const exists = filteredOptionsKua.value.find((o) => o.value === option.value);
        if (!exists) {
            filteredOptionsKua.value.push(option);
        }
    } else {
        filteredOptionsKua.value = filteredOptionsKua.value.filter((o) => o.value !== option.value);
    }
    return matches;
};

const customFilterMethodJian = ({ searchValue, option }) => {
    const itemLabel = `${option.label}`;
    const matches = itemLabel.toLowerCase().includes(searchValue.toLowerCase());
    if (matches) {
        const exists = filteredOptionsJian.value.find((o) => o.value === option.value);
        if (!exists) {
            filteredOptionsJian.value.push(option);
        }
    } else {
        filteredOptionsJian.value = filteredOptionsJian.value.filter((o) => o.value !== option.value);
    }
    return matches;
};

const getDataUsercodeZhu = () => {
    getByUserCode(id.value,curZhuListCode.value).then(r => {
        if (curZhuListCode.value == 'null' || curZhuListCode.value == null) {
            checkAllZhu.value=false
            filteredOptions.value=[]
            curZhuListCode.value=[]
        }
        curZhuList.value = r.data.zhuList?r.data.zhuList:[]
    })
}

const getDataUsercodeKua = () => {
    getByUserCode(id.value,curKuaListCode.value).then(r => {
        if (curKuaListCode.value == 'null' || curKuaListCode.value == null) {
            checkAllKua.value=false
            filteredOptionsKua.value=[]
            curKuaListCode.value=[]
        }
        curKuaList.value = r.data.kuaList?r.data.kuaList:[]
    })
}

const getDataUsercodeJian = () => {
    getByUserCode(id.value,curJianListCode.value).then(r => {
        if (curJianListCode.value == 'null' || curJianListCode.value == null) {
            checkAllJian.value=false
            filteredOptionsJian.value=[]
            curJianListCode.value=[]
        }
        curJianList.value = r.data.jianList?r.data.jianList:[]
    })
}

function handleRowClick(row) {
    curJianListCode.value=[]
    curKuaListCode.value=[]
    curZhuListCode.value=[]
    getByUserCode(row.id,'','').then(r => {
        curZhuList.value = r.data.zhuList?r.data.zhuList:[]
        curKuaList.value = row.kuaList?row.kuaList:[]
        curJianList.value = row.jianList?row.jianList:[]

    })
    id.value=row.id
    // 重置内部修改按钮
    zhuXiu.value = true
    kuaXiu.value = true
    jianXiu.value = true
    zhuDisable.value = true
    kuaDisable.value = true
    jianDisable.value = true
    // proxy.$modal.alert(row)
    currentRow.value = row
    showPostSet.value = true
    // 将主岗、跨岗、兼岗的列表传给对应变量
    curZhuList.value = row.zhuList?row.zhuList:[]
    zhuCurIds.value = curZhuList.value.map((item) => item.postId)

    curKuaList.value = row.kuaList?row.kuaList:[]
    kuaCurIds.value = curKuaList.value.map((item) => item.postId)
    curZhuList1.value = JSON.parse(JSON.stringify(curZhuList.value));
    curKuaList1.value = JSON.parse(JSON.stringify(curKuaList.value));


    curJianList.value = row.jianList?row.jianList:[]
    jianCurIds.value = curJianList.value.map((item) => item.postId)
    // 当前员工ID、姓名
    curId.value = row.userCode
    curName.value = row.nickName
    // 加载基础权限信息
    loadBasicPermitList()
}

/** 单击选中行数据 */
function onClickRow(row) {
    proxy.$refs.tableRef.toggleRowSelection(row)
}

/**
 * 三岗共用
 */
const allPostsRef = ref()
const curTag = ref('')
const freshDialog = ref(false)
const allCurIds = ref([])
// 处理增加岗位
function onAddPosts(tag) {
    switch (tag) {
        case 'zhu':
            allCurIds.value = zhuCurIds.value
            break
        case 'kua':
            allCurIds.value = kuaCurIds.value
            break
        case 'jian':
            allCurIds.value = jianCurIds.value
            break
    }
    curTag.value = tag
    freshDialog.value = !freshDialog.value
    showSelectPost.value = true
}
// 将新选择的岗位合并到已有岗位数组中
function onHandleAddPosts() {
    const curAddList = allPostsRef.value.selectList
    let curIds
    switch (curTag.value) {
        case 'zhu':
            curIds = curZhuList.value.map((i) => i.postId)
            for (const item of curAddList) {
                if (!curIds.includes(item.postId)) {
                    curZhuList.value.push(item)
                }
            }
            currentRow.value.zhuList = curZhuList.value?curZhuList.value:[]
            onZhuSave()
            break
        case 'kua':
            curIds = curKuaList.value.map((i) => i.postId)
            for (const item of curAddList) {
                if (!curIds.includes(item.postId)) {
                    curKuaList.value.push(item)
                }
            }
            currentRow.value.kuaList = curKuaList.value?curKuaList.value:[]
            onKuaSave()
            break
        case 'jian':
            curIds = curJianList.value.map((i) => i.postId)
            for (const item of curAddList) {
                if (!curIds.includes(item.postId)) {
                    curJianList.value.push(item)
                }
            }
            currentRow.value.jianList = curJianList.value?curJianList.value:[]
            onJianSave()
            break
    }
    freshDialog.value = !freshDialog.value
    showSelectPost.value = false
    // 更新主岗、跨岗、兼岗的最新id列表
    zhuCurIds.value = curZhuList.value.map((item) => item.postId)
    kuaCurIds.value = curKuaList.value.map((item) => item.postId)
    jianCurIds.value = curJianList.value.map((item) => item.postId)
}

/**
 * 主岗相关
 */
const zhuMultiple = ref(true)
const zhuSingle = ref(true)
const zhuIds = ref([])
const zhuPostDescs= ref([])
const zhuDisable = ref(true)
const zhuXiu = ref(true)
function onZhuHandleSelectionChange(selection) {
    zhuIds.value = selection.map((item) => item.postId)
    zhuPostDescs.value=selection.map((item) => item.postDesc)
    zhuSingle.value = selection.length != 1
    zhuMultiple.value = !selection.length
}
function onZhuHandleDelete(row) {
    const postDescs = row.id||zhuPostDescs.value
    proxy.$modal
            .confirm(`是否确认删除该条数据项？`)
            .then(function () {
                return zhuDelPermit(currentRow.value.userCode, 1, postDescs)
            })
            .then(() => {
                getList()
                proxy.$modal.notifySuccess('删除成功')
                showPostSet.value = false
            })
            .catch(() => {})
}

// 保存主岗信息
function onZhuSave() {
    if(!currentRow.value.zhuList){
        currentRow.value.zhuList = []
    }
    if(!currentRow.value.kuaList){
        currentRow.value.kuaList = []
    }
    if(!currentRow.value.jianList){
        currentRow.value.jianList = []
    }
    currentRow.value.zhuList = curZhuList.value
    zhuSavePermit(currentRow.value).then(() => {
        proxy.$modal.notifySuccess('保存成功')
    })
    getList()
}
function onZhuSaveXiu() {
  if(!currentRow.value.zhuList){
    currentRow.value.zhuList = []
  }
  if(!currentRow.value.kuaList){
    currentRow.value.kuaList = []
  }
  if(!currentRow.value.jianList){
    currentRow.value.jianList = []
  }
  currentRow.value.zhuList = curZhuList.value
  zhuSavePermitXiu(currentRow.value).then(() => {
    proxy.$modal.notifySuccess('保存成功')
  })
  getList()
}
function onZhuEdit() {

    if (!zhuXiu.value) {
        onZhuSaveXiu()
    }
    zhuXiu.value = !zhuXiu.value
    zhuDisable.value = !zhuDisable.value
}

/**
 * 跨岗相关
 */
const kuaMultiple = ref(true)
const kuaSingle = ref(true)
const kuaIds = ref([])
const kuaPostDescs= ref([])
const kuaDisable = ref(true)
const kuaXiu = ref(true)

function onKuaHandleSelectionChange(selection) {
    kuaIds.value = selection.map((item) => item.postId)
    kuaPostDescs.value=selection.map((item) => item.postDesc)
    kuaSingle.value = selection.length != 1
    kuaMultiple.value = !selection.length
}
function onKuaHandleDelete(row) {
  const postDescs = row.id||kuaPostDescs.value
    proxy.$modal
            .confirm(`是否确认删除该条数据项？`)
            .then(function () {
                return zhuDelPermit(currentRow.value.userCode, 2, postDescs)
            })
            .then(() => {
                getList()
                proxy.$modal.notifySuccess('删除成功')
                showPostSet.value = false
            })
            .catch(() => {})
}
// 保存跨岗信息
function onKuaSave() {
    if(!currentRow.value.zhuList){
        currentRow.value.zhuList = []
    }
    if(!currentRow.value.kuaList){
        currentRow.value.kuaList = []
    }
    if(!currentRow.value.jianList){
        currentRow.value.jianList = []
    }
    currentRow.value.kuaList = curKuaList.value
    zhuSavePermit(currentRow.value).then(() => {
        getList()
        proxy.$modal.notifySuccess('保存成功')
    })
}
function onKuaSaveXiu() {
  if(!currentRow.value.zhuList){
    currentRow.value.zhuList = []
  }
  if(!currentRow.value.kuaList){
    currentRow.value.kuaList = []
  }
  if(!currentRow.value.jianList){
    currentRow.value.jianList = []
  }
  currentRow.value.kuaList = curKuaList.value
  zhuSavePermitXiu(currentRow.value).then(() => {
    getList()
    proxy.$modal.notifySuccess('保存成功')
  })
}

function onKuaEdit() {
    if (!kuaXiu.value) {
        onKuaSaveXiu()
    }
    kuaXiu.value = !kuaXiu.value
    kuaDisable.value = !kuaDisable.value
}

/**
 * 兼岗相关
 */
const jianMultiple = ref(true)
const jianSingle = ref(true)
const jianIds = ref([])
const jianPostDescs= ref([])
const jianDisable = ref(true)
const jianXiu = ref(true)
function onJianHandleSelectionChange(selection) {
    jianIds.value = selection.map((item) => item.postId)
    jianPostDescs.value=selection.map((item) => item.postDesc)
    jianSingle.value = selection.length != 1
    jianMultiple.value = !selection.length
}
function onJianHandleDelete(row) {
  const postDescs = row.id||jianPostDescs.value
    proxy.$modal
            .confirm(`是否确认删除该条数据项？`)
            .then(function () {
                return zhuDelPermit(currentRow.value.userCode, 3, postDescs)
            })
            .then(() => {
                getList()
                proxy.$modal.notifySuccess('删除成功')
                showPostSet.value = false
            })
            .catch(() => {})
}
// 保存主岗信息
function onJianSave() {
    if(!currentRow.value.zhuList){
        currentRow.value.zhuList = []
    }
    if(!currentRow.value.kuaList){
        currentRow.value.kuaList = []
    }
    if(!currentRow.value.jianList){
        currentRow.value.jianList = []
    }
    currentRow.value.jianList = curJianList.value
    zhuSavePermit(currentRow.value).then(() => {
        getList()
        proxy.$modal.notifySuccess('保存成功')
    })
}
function onJianSaveXiu() {
  if(!currentRow.value.zhuList){
    currentRow.value.zhuList = []
  }
  if(!currentRow.value.kuaList){
    currentRow.value.kuaList = []
  }
  if(!currentRow.value.jianList){
    currentRow.value.jianList = []
  }
  currentRow.value.jianList = curJianList.value
  zhuSavePermitXiu(currentRow.value).then(() => {
    getList()
    proxy.$modal.notifySuccess('保存成功')
  })
}
function onJianEdit() {
    if (!jianXiu.value) {
        onJianSaveXiu()
    }
    jianXiu.value = !jianXiu.value
    jianDisable.value = !jianDisable.value
}


function addUserPermit(){
    console.log('currentSelectedUser.value', currentSelectedUser.value)
    let currUser
    for(let item of userList.value){
        if (item.userCode === currentSelectedUser.value){
            currUser = item
            // 如果用户没有usercode，不得进行下面的操作
            if (XEUtils.isEmpty(currUser.userCode)){
                proxy.$modal.confirm("当前用户没有userCode，请重新选择或维护userCode")
                return
            }
            form.value.userCode = currUser.userCode;
            form.value.deptId = currUser.deptId;
            form.value.myTeam = currUser.myTeam;

            addPermit(form.value).then((response) => {
                proxy.$modal.msgSuccess('新增成功')
                open.value = false
                getList()
            })
        }
    }
}

// 表格高度动态变化
const tableHeight = ref(500)
const calculateFirstSectionHeight = () => {
    // 获取当前窗口的高度
    const windowHeight = window.innerHeight;
    // 偏移量，即需要减去的像素值
    const offset = 300;
    //转换为字符串，并添加单位 'px'，将
    tableHeight.value = `${windowHeight - offset}px`;
    //打印高度
    console.log(tableHeight.value);
}

// 用户导入参数
const upload = reactive({
    // 是否显示弹出层（用户导入）
    open: false,
    // 弹出层标题（用户导入）
    title: '',
    // 是否禁用上传
    isUploading: false,
    // 是否更新已经存在的用户数据
    updateSupport: 0,
    // 设置上传的请求头部
    headers: { Authorization: `Bearer ${getToken()}` },
    // 上传的地址
    url: `${import.meta.env.VITE_APP_BASE_API}/work/permit/importData`
})

const handleFileUploadProgress = () => {
    upload.isUploading = true
}
// 文件上传成功处理
const handleFileSuccess = (response, file) => {
    upload.open = false
    upload.isUploading = false
    proxy.$refs.uploadRef.handleRemove(file)
    proxy.$alert(
            `<div style='overflow: auto;overflow-x: hidden;max-height: 70vh;padding: 10px 20px 0;'>${response.msg}</div>`,
            '导入结果',
            { dangerouslyUseHTMLString: true }
    )
    getList()
}
// 提交上传文件
function submitFileForm() {
    proxy.$refs.uploadRef.submit()
}

function handleImport() {
    upload.title = '岗位权限导入'
    upload.open = true
}

function importTemplate() {
    proxy.download('work/permit/importTemplate', {}, `Permit_template_${new Date().getTime()}.xlsx`)
}

// 初始化单据主数据列表
function initMDataList() {
  listAllWorkDocumenMdata().then((response) => {
    mDataList.value = response.data
  })
}

onMounted(() => {
    // 调用 calculateFirstSectionHeight 函数来计算并更新第一部分的 高
    calculateFirstSectionHeight();
    // 使用 window.addEventListener 监听窗口大小变化事件，在窗口大小发生变化时自动重新计算和更新第一部分的高度。
    window.addEventListener('resize', calculateFirstSectionHeight);
})

onBeforeUnmount(() => {
    // 取消监听窗口大小变化事件，以避免出现内存泄漏。
    window.removeEventListener('resize', calculateFirstSectionHeight);
})

function getDescSelect() {
    permitli().then((response) => {
        descLi.value=response.data
    })

}

getDescSelect()
getList()
</script>

<style lang="scss" scoped>
.post-tag {
  margin: 2px;
}
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  position: relative;
  overflow: visible;
}

.more-text {
  margin-right: 16px;
  /*font-weight: bold;*/
}
.post-card {
  margin-bottom: 20px;
  overflow: visible;
}
.f-w {
  font-weight: bold;
}
.el-drawer.rtl.open {
  background-color: #f2f5f5;
}
.common-card {
  margin-bottom: 20px;
  border: 0px;
  border-radius: 10px;
  padding: 10px;
}
.common-card-form {
  margin-bottom: 20px;
  border: 0px;
  border-radius: 10px;
  padding: 10px;
  padding: 10px 10px 0px 10px !important;
}
.drawer-title {
  font-weight: bold;
  font-size: 16px;
  color: #000000;
}
.tip-text {
  font-size: small;
  color: #418ab3;
}
.tool-item {
  margin-left: 12px;
}
.checkbox_overflow {
  overflow: scroll;
  max-height: 200px;
  overflow-x: hidden;
  margin-bottom: 15px;
  .checkbox_item {
    margin-left: 10px;
  }
}
:deep(.el-descriptions__label.el-descriptions__cell.is-bordered-label) {
  width: 130px;
}
.form-mb-0 {
  :deep(.el-form-item--default) {
    margin-bottom: 0px;
  }
}
.el-item-width {
  .el-form-item {
    width: 300px;
  }
}
.text-ellipsis{
  overflow:hidden;
  white-space: nowrap;
  text-overflow: ellipsis;
  -o-text-overflow:ellipsis;
  // others
  display:inline-block;
  font-size: 13px;
}


</style>

