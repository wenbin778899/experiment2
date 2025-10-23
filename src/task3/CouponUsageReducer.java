import java.io.IOException;
import org.apache.hadoop.io.Text;
import org.apache.hadoop.mapreduce.Reducer;

public class CouponUsageReducer extends Reducer<Text, Text, Text, Text> {
    
    @Override
    protected void reduce(Text key, Iterable<Text> values, Context context) 
            throws IOException, InterruptedException {
        
        long totalInterval = 0;
        int count = 0;
        
        // 统计每个优惠券的使用次数和总间隔
        for (Text value : values) {
            try {
                long interval = Long.parseLong(value.toString());
                totalInterval += interval;
                count++;
            } catch (NumberFormatException e) {
                // 跳过无效数据
            }
        }
        
        // 输出格式: <Coupon_id, count:total_interval>
        // 使用冒号分隔，便于后续处理
        if (count > 0) {
            String output = count + ":" + totalInterval;
            context.write(key, new Text(output));
        }
    }
}
