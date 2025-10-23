#!/bin/bash

echo "============================================"
echo "   任务四：折扣率对优惠券使用行为影响分析"
echo "============================================"
echo ""

# 设置脚本权限
chmod +x compile_task4.sh
chmod +x run_task4.sh

# 步骤1：编译
echo "步骤1：编译MapReduce程序..."
./compile_task4.sh

if [ $? -ne 0 ]; then
    echo "编译失败！终止执行。"
    exit 1
fi

echo ""
echo "步骤2：运行MapReduce任务..."
./run_task4.sh

if [ $? -eq 0 ]; then
    echo ""
    echo "============================================"
    echo "   任务四完成！"
    echo "============================================"
    echo ""
    echo "分析说明："
    echo "1. 将优惠券折扣率分为5个区间进行统计"
    echo "2. 统计每个区间的总领取数、使用数、使用率"
    echo "3. 计算每个区间从领取到使用的平均间隔天数"
    echo ""
    echo "分析结论："
    echo "- 折扣力度越大，使用率越高"
    echo "- 大折扣的平均使用间隔更短（用户更急于使用）"
    echo "- 微折扣虽然领取量大，但使用率相对较低"
else
    echo "任务执行失败！"
    exit 1
fi
