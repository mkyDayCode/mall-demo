<template>
  <div>
    <el-form :inline="true" :model="pageData" class="demo-form-inline">
      <el-form-item label="搜索订单">
        <el-input v-model="pageData.param" placeholder="请输入查询订单商品名"></el-input>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="selectOrder" icon="el-icon-search"></el-button>
      </el-form-item>
    </el-form>
    <el-button type="primary" @click="dialogFormVisibleAdd=true">新增订单</el-button>
    <el-table
      :data="tableData"
      border
      style="width: 100%">
      <el-table-column
        type="index"
        label="序号"
        align="center"
        width="60">
      </el-table-column>
      <el-table-column
        prop="orderId"
        label="ID"
        align="center"
        width="60">
      </el-table-column>
      <el-table-column
        prop="outTradeNo"
        label="订单号"
        align="center"
        width="180">
      </el-table-column>
      <el-table-column
        prop="productName"
        label="商品名"
        align="center"
        width="180">
      </el-table-column>
      <el-table-column
        prop="productPrice"
        label="商品价格"
        align="center"
        width="100">
      </el-table-column>
      <el-table-column
        prop="shoppingCarUsername"
        label="购买人姓名"
        align="center"
        width="100">
      </el-table-column>
      <el-table-column
        prop="productAmount"
        label="订单数量"
        align="center"
        width="60">
      </el-table-column>
      <el-table-column
        prop="createTime"
        label="日期"
        align="center"
        width="180">
      </el-table-column>
      <el-table-column
        label="操作"
        align="center"
        width="180">
        <template slot-scope="scope">
          <el-button @click="deleteOrder(scope.row.orderId,scope.row.outTradeNo)" type="danger" size="small" icon="el-icon-delete"></el-button>
          <el-button @click="openUpdateWindow(scope.row.orderId,scope.row.outTradeNo,scope.row.productName,scope.row.productPrice,scope.row.productAmount)" type="primary" size="small" icon="el-icon-edit"></el-button>
        </template>
      </el-table-column>
    </el-table>
    <div class="block">
      <el-pagination
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
        :current-page="pageData.page"
        :page-sizes="[2,5,10]"
        :page-size="pageData.size"
        layout="total, sizes, prev, pager, next, jumper"
        :total="total">
      </el-pagination>
    </div>
    <!--修改弹窗 -->
    <el-dialog title="修改订单" :visible.sync="dialogFormVisibleUpdate">
      <el-form :model="updateOrder">
        <el-form-item label="ID" :label-width="formLabelWidth">
          <el-input v-model="updateOrder.orderId" autocomplete="off"disabled></el-input>
        </el-form-item>
        <el-form-item label="订单号" :label-width="formLabelWidth">
          <el-input v-model="updateOrder.outTradeNo" autocomplete="off"  ></el-input>
        </el-form-item>
        <el-form-item label="商品名" :label-width="formLabelWidth">
          <el-input v-model="updateOrder.productName" autocomplete="off"></el-input>
        </el-form-item>
        <el-form-item label="商品价格" :label-width="formLabelWidth">
          <el-input v-model="updateOrder.productPrice" autocomplete="off"></el-input>
        </el-form-item>
        <el-form-item label="商品数量" :label-width="formLabelWidth">
          <el-input v-model="updateOrder.productAmount" autocomplete="off" type="number"></el-input>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button @click="dialogFormVisibleUpdate = false">取 消</el-button>
        <el-button type="primary" @click="updateOrderOne">确 定</el-button>
      </div>
    </el-dialog>
    <!--新增弹窗 -->
    <el-dialog title="新增订单" :visible.sync="dialogFormVisibleAdd">
      <el-form :model="addOrder">
        <el-form-item label="订单号" :label-width="formLabelWidth">
          <el-input v-model="addOrder.outTradeNo" autocomplete="off" ></el-input>
        </el-form-item>
        <el-form-item label="商品名" :label-width="formLabelWidth">
          <el-input v-model="addOrder.productName" autocomplete="off" ></el-input>
        </el-form-item>
        <el-form-item label="商品价格" :label-width="formLabelWidth">
          <el-input v-model="addOrder.productPrice" autocomplete="off"  ></el-input>
        </el-form-item>
        <el-form-item label="购买人姓名" :label-width="formLabelWidth">
          <el-input v-model="addOrder.shoppingCarUsername" autocomplete="off"></el-input>
        </el-form-item>
        <el-form-item label="商品数量" :label-width="formLabelWidth">
          <el-input v-model="addOrder.productAmount" autocomplete="off" type="number"></el-input>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button @click="dialogFormVisibleAdd = false">取 消</el-button>
        <el-button type="primary" @click="addOrderOne">确 定</el-button>
      </div>
    </el-dialog>


  </div>
</template>

<script>
  export default {
    data() {
      return {
        imageUrl: this.$imageUrl,
        tableData: [],
        pageData: {
          page: 1,
          size: 5,
          param: null
        },
        total: 0,
        updateOrder :{
          orderId:0,
          outTradeNo:null,
          productName:null,
          productPrice:null,
          productAmount:null,
        },
        dialogFormVisibleUpdate:false,
        formLabelWidth:'120px',
        addOrder :{
          orderId:0,
          outTradeNo:null,
          productName:null,
          productPrice:null,
          shoppingCarUsername:null,
          productAmount:null,
        },
        dialogFormVisibleAdd:false,
      }
    },
    methods: {
      loadTableData() {
        let _this = this;
        _this.$axios({
          url: 'order/findOrders',
          method: 'get',
          params: _this.pageData,
        }).then(res => {
          _this.tableData = res.data.data.records;
          _this.total = res.data.data.total;
        }).catch(error => {
          console.log(error);
          _this.$message.error('load table data error');
        })
      },
      deleteOrder(orderId,outTradeNo){//删除
        let _this=this;
        _this.$confirm('此操作将删除订单号为'+outTradeNo+'的订单信息, 是否继续?', '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        }).then(() => {
          _this.$axios({
            url:'order/deleteOrder/'+orderId,
            method: 'delete'
          }).then(res=>{
            if(res.data.status===200){
              _this.$message.success(res.data.msg)
              setTimeout(()=>{
                _this.loadTableData();
              },500);
            }else{
              _this.$message.error(res.data.msg);
            }
          }).catch(error=>{
            console.log(error);
            _this.$message.error('delete order error');
          })
        }).catch(error => {
          _this.loadTableData();
        });
      },
      //修改信息弹窗的内容
      openUpdateWindow(orderId,outTradeNo,productName,productPrice,productAmount) {
        this.updateOrder ={
          orderId:orderId,
          outTradeNo:outTradeNo,
          productName:productName,
          productPrice:productPrice,
          productAmount:productAmount,
        },
          this.dialogFormVisibleUpdate = true;
      },
      handleSizeChange(val) {//size变化之后执行的函数
        this.pageData.size=val;
        this.loadTableData();
      },
      handleCurrentChange(val) {//page变化之后执行的函数
        this.pageData.page=val;
        this.loadTableData();
      },
      selectOrder(){//模糊分页查询
        this.pageData.page=1;
        this.loadTableData();
      },
      updateOrderOne(){
        let _this=this;
        let updateData=_this.updateOrder;
        // if(updateData.role.roleName==='admin'){
        //   updateData.role.roleId=1;
        // }else{
        //   updateData.role.roleId=2;
        // }
        _this.$axios({
          url:"order/updateOrder",
          method:"put",
          data:JSON.stringify(updateData),
        }).then(res=>{
          if(res.data.status===200){
            _this.$message.success(res.data.msg);
            setTimeout(()=>{
              _this.dialogFormVisibleUpdate=false;
              _this.loadTableData();
            },500)
          }else{
            _this.$message.error(res.data.msg);
          }
        }).catch(error=>{
          console.log(error);
          _this.$message.error('update order error');
        })
      },
      addOrderOne(){
        let _this=this;
        let addData=_this.addOrder;
        // if(addData.role.roleName==='admin'){
        //   addData.role.roleId=1;
        // }else{
        //   addData.role.roleId=2;
        // }
        _this.$axios({
          url:"order/addOrder",
          method:"post",
          data:JSON.stringify(addData),
        }).then(res=>{
          if(res.data.status===200){
            _this.$message.success(res.data.msg);
            setTimeout(()=>{
              _this.dialogFormVisibleAdd=false;
              _this.loadTableData();
            },500)
          }else{
            _this.$message.error(res.data.msg);
          }
        }).catch(error=>{
          console.log(error);
          _this.$message.error('add order error');
        })
      },
    },
    created() {
      this.loadTableData();
    }
  }
</script>

<style scoped>

</style>
