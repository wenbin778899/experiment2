#!/bin/bash

echo "============================================"
echo "   任务二：商家与消费者距离统计"
echo "============================================"
echo ""

# 设置脚本权限
chmod +x compile_task2.sh
chmod +x run_task2.sh

# 步骤1：编译
echo "步骤1：编译MapReduce程序..."
./compile_task2.sh

if [ $? -ne 0 ]; then
    echo "编译失败！终止执行。"
    exit 1
fi

echo ""
echo "步骤2：运行MapReduce任务..."
./run_task2.sh

if [ $? -eq 0 ]; then
    echo ""
    echo "============================================"
    echo "   任务二完成！"
    echo "============================================"
    echo ""
    echo "输出格式说明："
    echo "<Merchant_id> TAB 距离x的消费者人数: <数量>"
    echo ""
    echo "说明："
    echo "- 距离范围: 0-10"
    echo "- 消费者人数: 指在该距离上与商家有交互的唯一用户数"
    echo "- 每个商家会有多行输出，对应不同距离的统计"
else
    echo "任务执行失败！"
    exit 1
fi
