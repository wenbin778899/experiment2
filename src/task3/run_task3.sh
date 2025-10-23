#!/bin/bash

echo "=== 准备HDFS环境 ==="
# 删除旧的输出目录（如果存在）
hadoop fs -rm -r /output/task3 2>/dev/null

# 确保输入数据已经在HDFS中
hadoop fs -test -e /input/ccf_offline_stage1_train.csv
if [ $? -ne 0 ]; then
    echo "上传线下训练数据到HDFS..."
    hadoop fs -put dataset/ccf_offline_stage1_train.csv /input/
fi

echo "=== 运行MapReduce任务 ==="
# 只处理线下数据文件
hadoop jar couponusage.jar CouponUsageDriver /input/ccf_offline_stage1_train.csv /output/task3

if [ $? -eq 0 ]; then
    echo "=== 任务完成！处理结果 ==="
    echo ""
    
    # 下载MapReduce结果
    hadoop fs -get /output/task3/part-r-00000 ./task3_raw.txt
    
    echo "=== 后处理：筛选和排序 ==="
    
    # 1. 计算总使用次数（注意：第一列是count，第二列是total_interval）
    total_usage=$(awk -F'\t|:' '{sum += $2} END {print sum}' task3_raw.txt)
    echo "总使用次数: $total_usage"
    
    # 2. 计算1%阈值
    threshold=$(echo "$total_usage * 0.01" | bc)
    echo "1%阈值: $threshold"
    
    # 3. 筛选使用次数 > 1%的优惠券，计算平均间隔并排序
    awk -F'\t|:' -v threshold="$threshold" '
    {
        coupon_id = $1
        count = $2
        total_interval = $3
        
        if (count > threshold) {
            avg_interval = total_interval / count
            printf "%s\t%.2f\n", coupon_id, avg_interval
        }
    }' task3_raw.txt | sort -k2 -n > task3_result.txt
    
    echo ""
    echo "=== 筛选后的结果（按平均间隔排序）==="
    echo "结果行数:"
    wc -l task3_result.txt
    echo ""
    echo "前20个优惠券（平均间隔最短）:"
    head -20 task3_result.txt
    echo ""
    echo "后20个优惠券（平均间隔最长）:"
    tail -20 task3_result.txt
    echo ""
    echo "结果已保存到: task3_result.txt"
else
    echo "MapReduce任务执行失败！"
    exit 1
fi
