#!/bin/bash

echo "=== 准备HDFS环境 ==="
# 删除旧的输出目录（如果存在）
hadoop fs -rm -r /output/task1 2>/dev/null

# 创建HDFS输入目录（如果不存在）
hadoop fs -mkdir -p /input

# 上传数据文件到HDFS（如果还没上传）
echo "检查HDFS中的数据文件..."
hadoop fs -test -e /input/ccf_offline_stage1_train.csv
if [ $? -ne 0 ]; then
    echo "上传线下训练数据到HDFS..."
    hadoop fs -put dataset/ccf_offline_stage1_train.csv /input/
fi

hadoop fs -test -e /input/ccf_online_stage1_train.csv
if [ $? -ne 0 ]; then
    echo "上传线上训练数据到HDFS..."
    hadoop fs -put dataset/ccf_online_stage1_train.csv /input/
fi

echo "=== 运行MapReduce任务 ==="
hadoop jar couponstat.jar CouponStatDriver /input /output/task1

if [ $? -eq 0 ]; then
    echo "=== 任务完成！查看结果 ==="
    echo ""
    echo "HDFS输出目录内容:"
    hadoop fs -ls /output/task1
    echo ""
    echo "结果内容:"
    hadoop fs -cat /output/task1/part-r-00000
    echo ""
    echo "=== 下载结果到本地 ==="
    hadoop fs -get /output/task1/part-r-00000 ./task1_result.txt
    echo "结果已保存到: task1_result.txt"
else
    echo "MapReduce任务执行失败！"
    exit 1
fi
