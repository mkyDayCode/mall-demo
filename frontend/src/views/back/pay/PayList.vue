<template>
  <div>
    <!--    搜索框-->

    <el-form :inline="true" :model="pageData" class="demo-form-inline">
      <el-form-item label="搜索支付信息">
        <el-input v-model="pageData.param" placeholder="请输入购买人或商品名称"></el-input>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="selectPay" icon="el-icon-search"></el-button>
      </el-form-item>
    </el-form>
<!--    新增按钮-->
    <el-button type="primary" @click="dialogFormVisibleAdd=true">新增支付信息</el-button>
    <el-table
      :data="tableData"
      border
      style="width: 100%">
      <el-table-column
        prop="payId"
        label="编号"
        align="center"
        width="130">
      </el-table-column>
      <el-table-column
        prop="outTradeNo"
        label="商户订单号"
        align="center"
        width="130">
      </el-table-column>
      <el-table-column
        prop="tradeNo"
        label="支付宝交易号"
        align="center"
        width="130">
      </el-table-column>
      <el-table-column
        prop="productName"
        label="商品名称"
        align="center"
        width="130">
      </el-table-column>
      <el-table-column
        prop="totalAmount"
        label="商品总价格"
        align="center"
        width="130">
      </el-table-column>
      <el-table-column
        prop="username"
        label="购买人"
        align="center"
        width="130">
      </el-table-column>
      <el-table-column
        prop="createTime"
        label="支付时间"
        align="center"
        width="160">
      </el-table-column>
      <el-table-column
        label="状态"
        align="center"
        width="120">
        <template slot-scope="scope">
          <el-switch
            v-model="scope.row.payState"
            active-color="#13ce66"
            inactive-color="#ff4949"
            :active-value=0
            :inactive-value=1
            @change="disablePay(scope.row.payId,scope.row.outTradeNo)">
          </el-switch>
        </template>
      </el-table-column>
      <el-table-column
        fixed="right"
        label="操作"
        align="center"
        width="130">
        <template slot-scope="scope">
          <el-button @click="deletePay(scope.row.payId,scope.row.outTradeNo)" type="danger" size="small" icon=el-icon-delete></el-button>
          <el-button @click="openUpdateWindow(scope.row.payId,scope.row.outTradeNo,scope.row.tradeNo,scope.row.productName,scope.row.totalAmount,scope.row.username)" type="primary" size="small" icon=el-icon-edit ></el-button>
        </template>
      </el-table-column>
    </el-table>
    <!--    分页-->
    <div class="block">
      <el-pagination
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
        :current-page="pageData.page"
        :page-sizes="[5, 10, 15, 20]"
        :page-size="pageData.size"
        layout="total, sizes, prev, pager, next, jumper"
        :total="total">
      </el-pagination>
    </div>
<!--    修改弹窗-->
    <el-dialog title="修改支付信息" :visible.sync="dialogFormVisibleUpdate">
      <el-form :model="updatePay">
        <el-form-item label="ID" :label-width="formLabelWidth">
          <el-input v-model="updatePay.payId" autocomplete="off" disabled></el-input>
        </el-form-item>
        <el-form-item label="商户订单号" :label-width="formLabelWidth">
          <el-input v-model="updatePay.outTradeNo" autocomplete="off" disabled></el-input>
        </el-form-item>
        <el-form-item label="支付宝交易号" :label-width="formLabelWidth">
          <el-input v-model="updatePay.tradeNo" autocomplete="off"></el-input>
        </el-form-item>
        <el-form-item label="商品名称" :label-width="formLabelWidth">
          <el-select v-model="updatePay.productName" placeholder="请选择商品">
            <el-option label="牛奶" value="牛奶"></el-option>
            <el-option label="巧克力" value="巧克力"></el-option>
            <el-option label="曲奇饼干" value="曲奇饼干"></el-option>
            <el-option label="酸奶" value="酸奶"></el-option>
            <el-option label="水果" value="水果"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="商品总价格" :label-width="formLabelWidth">
          <el-input v-model="updatePay.totalAmount" autocomplete="off"></el-input>
        </el-form-item>
        <el-form-item label="购买人" :label-width="formLabelWidth">
          <el-input v-model="updatePay.username" autocomplete="off"></el-input>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button @click="dialogFormVisibleUpdate = false">取 消</el-button>
        <el-button type="primary" @click="updateOnePay">确 定</el-button>
      </div>
    </el-dialog>
<!--    -->
    <el-dialog title="新增支付信息" :visible.sync="dialogFormVisibleAdd">
      <el-form :model="addPay">
        <el-form-item label="商户订单号" :label-width="formLabelWidth">
          <el-input v-model="addPay.outTradeNo" autocomplete="off" type="number"></el-input>
        </el-form-item>
        <el-form-item label="支付宝交易号" :label-width="formLabelWidth">
          <el-input v-model="addPay.tradeNo" autocomplete="off" type="number"></el-input>
        </el-form-item>
        <el-form-item label="商品名称" :label-width="formLabelWidth">
          <el-select v-model="addPay.productName" placeholder="请选择商品">
            <el-option label="牛奶" value="牛奶"></el-option>
            <el-option label="巧克力" value="巧克力"></el-option>
            <el-option label="曲奇饼干" value="曲奇饼干"></el-option>
            <el-option label="酸奶" value="酸奶"></el-option>
            <el-option label="水果" value="水果"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="商品总价格" :label-width="formLabelWidth">
          <el-input v-model="addPay.totalAmount" autocomplete="off"></el-input>
        </el-form-item>
        <el-form-item label="购买人" :label-width="formLabelWidth">
          <el-input v-model="addPay.username" autocomplete="off"></el-input>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button @click="dialogFormVisibleAdd = false">取 消</el-button>
        <el-button type="primary" @click="addOnePay">确定</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
  export default {
    data() {
      return {
        tableData: [],
        pageData: {
          page: 1,
          size: 5,
          param: '',
        },
        total: 0,
        updatePay:{
          payId:0,
          outTradeNo:1,
          tradeNo:1,
          productName:null,
          totalAmount:5,
          username:null,
        },
        dialogFormVisibleUpdate:false,
        formLabelWidth:'120px',
        addPay:{
          outTradeNo:1,
          tradeNo:1,
          productName:null,
          totalAmount:5,
          username:null,
        },
        dialogFormVisibleAdd:false,
      }
    },
    methods: {
      loadTableData() {
        let _this = this;
        _this.$axios({
          url: 'pay/findPays',
          method: 'get',
          params: _this.pageData,
        }).then(res => {
          _this.tableData = res.data.data.records;
          _this.total = res.data.data.total;

        }).catch(error => {
          console.log(error);
          _this.$message.error('logout table data error');
        });
      },
      //新加参数
      deletePay(payId,outTradeNo) {
        console.log(outTradeNo);
        let _this=this;
        this.$confirm('此操作将删除'+outTradeNo+', 是否继续?', '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning',
        }).then(() => {
          this.$axios({
            url:'pay/deletePay/'+payId,
            method: 'delete'
          }).then(res=> {
            if (res.data.status === 200) {
              _this.$message.success(res.data.msg);
              setTimeout(() => {
                //对应path属性的值
                _this.loadTableData();
              }, 500);
            } else {
              _this.$message.error(res.data.msg);
            }
          }).catch(error => {
            console.log(error);
            _this.$message.error('delete pay error');
          }).catch(error => {
            _this.loadTableData();
          })
        });
      },
      openUpdateWindow(payId,outTradeNo,tradeNo,productName,totalAmount,username) {
            this.updatePay={
              payId:payId,
              outTradeNo:outTradeNo,
              tradeNo:tradeNo,
              productName:productName,
              totalAmount:totalAmount,
              username:username,
            };
        this.dialogFormVisibleUpdate=true;
      },
      updateOnePay(){
        let _this=this;
        let updateData=_this.updatePay;
        //是否需要进行时间的更新
        this.$axios({
          url:'pay/updatePay',
          method: 'put',
          data:JSON.stringify(updateData),
        }).then(res=> {
          if(res.data.status === 200) {
            _this.$message.success(res.data.msg);
            setTimeout(() => {
              //对应path属性的值
              _this.dialogFormVisibleUpdate=false;
              _this.loadTableData();
            }, 500);
          } else {
            _this.$message.error(res.data.msg);
          }

          }).catch(error => {
            console.log(error);
            _this.$message.error('update pay error');
          })
      },
      addOnePay(){
        let _this=this;
        let addData=_this.addPay;
        this.$axios({
          url:'pay/addPay',
          method: 'post',
          data:JSON.stringify(addData),
        }).then(res=> {
          if(res.data.status === 200) {
            _this.$message.success(res.data.msg);
            setTimeout(() => {
              //对应path属性的值
              _this.dialogFormVisibleAdd=false;
              _this.loadTableData();
            }, 500);
          } else {
            _this.$message.error(res.data.msg);
          }
        }).catch(error => {
          console.log(error);
          _this.$message.error('add pay error');
        })
      },
      handleSizeChange(val) {
        this.pageData.size=val;
        this.loadTableData();
      },
      handleCurrentChange(val) {
        this.pageData.page=val;
        this.loadTableData();
      },
      selectPay(){
        this.pageData.page=1;
        this.loadTableData();
      },
      disablePay(payId,outTradeNo){
        let _this=this;
        this.$confirm('此操作将禁用'+outTradeNo+', 是否继续?', '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning',
          center: true
        }).then(() => {
          this.$axios({
            url:'pay/disablePay/'+payId,
            method: 'delete'
          }).then(res => {
            if (res.data.status === 200) {
              _this.$message.success(res.data.msg);
              setTimeout(() => {
                //对应path属性的值
                _this.loadTableData();
              }, 500);
            } else {
              _this.$message.error(res.data.msg);
            }
          }).catch(error => {
            console.log(error);
            _this.$message.error('disabled pay error');
          }).catch(error => {
            _this.loadTableData();
          })
        });
      },
    },
    created() {
      this.loadTableData();
    }
  }
</script>

<style scoped>

</style>
