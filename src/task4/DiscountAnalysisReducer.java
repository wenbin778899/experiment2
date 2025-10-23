import java.io.IOException;
import org.apache.hadoop.io.Text;
import org.apache.hadoop.mapreduce.Reducer;

public class DiscountAnalysisReducer extends Reducer<Text, Text, Text, Text> {
    
    @Override
    protected void reduce(Text key, Iterable<Text> values, Context context) 
            throws IOException, InterruptedException {
        
        int usedCount = 0;
        int unusedCount = 0;
        long totalInterval = 0;
        
        // 统计每个折扣区间的使用情况
        for (Text value : values) {
            String val = value.toString();
            
            if (val.startsWith("used:")) {
                usedCount++;
                try {
                    String intervalStr = val.substring(5);
                    long interval = Long.parseLong(intervalStr);
                    totalInterval += interval;
                } catch (Exception e) {
                    // 忽略解析错误
                }
            } else if (val.equals("unused")) {
                unusedCount++;
            }
        }
        
        int totalCount = usedCount + unusedCount;
        
        if (totalCount > 0) {
            // 计算使用率
            double usageRate = (double) usedCount / totalCount * 100;
            
            // 计算平均使用间隔
            double avgInterval = usedCount > 0 ? (double) totalInterval / usedCount : 0;
            
            // 输出格式: <折扣类别, 总领取数:使用数:未使用数:使用率:平均间隔>
            String output = String.format("%d\t%d\t%d\t%.2f%%\t%.2f天", 
                totalCount, usedCount, unusedCount, usageRate, avgInterval);
            
            context.write(key, new Text(output));
        }
    }
}
