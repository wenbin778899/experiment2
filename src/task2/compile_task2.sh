#!/bin/bash

echo "=== 编译Java源代码 ==="
# 设置Hadoop类路径
export HADOOP_CLASSPATH=$(hadoop classpath)

# 编译Java文件，指定目标版本为Java 11（Hadoop支持的版本）
javac -source 11 -target 11 -classpath $HADOOP_CLASSPATH -d . DistanceStatMapper.java DistanceStatReducer.java DistanceStatDriver.java

if [ $? -ne 0 ]; then
    echo "编译失败！"
    exit 1
fi

echo "=== 创建JAR文件 ==="
# 创建JAR包
jar -cvf distancestat.jar DistanceStatMapper.class DistanceStatReducer.class DistanceStatDriver.class

if [ $? -ne 0 ]; then
    echo "创建JAR文件失败！"
    exit 1
fi

echo "编译完成！生成文件: distancestat.jar"
