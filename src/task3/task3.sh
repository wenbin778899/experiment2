#!/bin/bash

echo "============================================"
echo "   任务三：优惠券平均消费间隔统计"
echo "============================================"
echo ""

# 设置脚本权限
chmod +x compile_task3.sh
chmod +x run_task3.sh

# 步骤1：编译
echo "步骤1：编译MapReduce程序..."
./compile_task3.sh

if [ $? -ne 0 ]; then
    echo "编译失败！终止执行。"
    exit 1
fi

echo ""
echo "步骤2：运行MapReduce任务并后处理..."
./run_task3.sh

if [ $? -eq 0 ]; then
    echo ""
    echo "============================================"
    echo "   任务三完成！"
    echo "============================================"
    echo ""
    echo "输出格式说明："
    echo "<Coupon_id> TAB <平均消费间隔(天)>"
    echo ""
    echo "说明："
    echo "- 只统计使用次数 > 总使用次数1%的优惠券"
    echo "- 平均间隔 = 从领取到使用的平均天数"
    echo "- 结果按平均间隔从小到大排序"
else
    echo "任务执行失败！"
    exit 1
fi
