#!/bin/bash

echo "============================================"
echo "   任务一：商家优惠券使用情况统计"
echo "============================================"
echo ""

# 设置脚本权限
chmod +x compile.sh
chmod +x run.sh

# 步骤1：编译
echo "步骤1：编译MapReduce程序..."
./compile.sh

if [ $? -ne 0 ]; then
    echo "编译失败！终止执行。"
    exit 1
fi

echo ""
echo "步骤2：运行MapReduce任务..."
./run.sh

if [ $? -eq 0 ]; then
    echo ""
    echo "============================================"
    echo "   任务一完成！"
    echo "============================================"
    echo ""
    echo "输出格式说明："
    echo "<Merchant_id> TAB <类型> TAB <负样本数> TAB <普通消费数> TAB <正样本数>"
    echo ""
    echo "其中类型为："
    echo "  - offline: 线下统计"
    echo "  - online:  线上统计"
    echo ""
    echo "负样本数：领取优惠券未使用"
    echo "普通消费数：未领取优惠券直接消费"
    echo "正样本数：领取优惠券并使用"
else
    echo "任务执行失败！"
    exit 1
fi
