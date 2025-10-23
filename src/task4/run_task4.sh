#!/bin/bash

echo "=== 准备HDFS环境 ==="
# 删除旧的输出目录（如果存在）
hadoop fs -rm -r /output/task4 2>/dev/null

# 确保输入数据已经在HDFS中
hadoop fs -test -e /input/ccf_offline_stage1_train.csv
if [ $? -ne 0 ]; then
    echo "上传线下训练数据到HDFS..."
    hadoop fs -put dataset/ccf_offline_stage1_train.csv /input/
fi

echo "=== 运行MapReduce任务 ==="
# 只处理线下数据文件
hadoop jar discountanalysis.jar DiscountAnalysisDriver /input/ccf_offline_stage1_train.csv /output/task4

if [ $? -eq 0 ]; then
    echo "=== 任务完成！查看结果 ==="
    echo ""
    echo "HDFS输出目录内容:"
    hadoop fs -ls /output/task4
    echo ""
    echo "=== 分析结果 ==="
    hadoop fs -cat /output/task4/part-r-00000 | sort
    echo ""
    echo "=== 下载结果到本地 ==="
    hadoop fs -get /output/task4/part-r-00000 ./task4_result.txt
    
    # 格式化输出
    echo ""
    echo "======================================================================"
    echo "折扣率对优惠券使用行为的影响分析"
    echo "======================================================================"
    echo ""
    printf "%-25s %-10s %-10s %-10s %-15s %-15s\n" "折扣类别" "总领取数" "使用数" "未使用数" "使用率" "平均使用间隔"
    echo "----------------------------------------------------------------------"
    
    sort task4_result.txt | while IFS=$'\t' read category total used unused rate interval; do
        printf "%-25s %-10s %-10s %-10s %-15s %-15s\n" "$category" "$total" "$used" "$unused" "$rate" "$interval"
    done
    
    echo "======================================================================"
    echo ""
    echo "结果已保存到: task4_result.txt"
else
    echo "MapReduce任务执行失败！"
    exit 1
fi
