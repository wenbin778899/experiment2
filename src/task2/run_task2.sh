#!/bin/bash

echo "=== 准备HDFS环境 ==="
# 删除旧的输出目录（如果存在）
hadoop fs -rm -r /output/task2 2>/dev/null

# 确保输入数据已经在HDFS中
hadoop fs -test -e /input/ccf_offline_stage1_train.csv
if [ $? -ne 0 ]; then
    echo "上传线下训练数据到HDFS..."
    hadoop fs -put dataset/ccf_offline_stage1_train.csv /input/
fi

echo "=== 运行MapReduce任务 ==="
# 只处理线下数据文件
hadoop jar distancestat.jar DistanceStatDriver /input/ccf_offline_stage1_train.csv /output/task2

if [ $? -eq 0 ]; then
    echo "=== 任务完成！查看结果 ==="
    echo ""
    echo "HDFS输出目录内容:"
    hadoop fs -ls /output/task2
    echo ""
    echo "结果内容（前50行）:"
    hadoop fs -cat /output/task2/part-r-00000 | head -50
    echo ""
    echo "=== 下载结果到本地 ==="
    hadoop fs -get /output/task2/part-r-00000 ./task2_result.txt
    echo "结果已保存到: task2_result.txt"
    echo ""
    echo "总计结果行数:"
    wc -l task2_result.txt
else
    echo "MapReduce任务执行失败！"
    exit 1
fi
