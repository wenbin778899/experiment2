import java.io.IOException;
import org.apache.hadoop.io.Text;
import org.apache.hadoop.mapreduce.Reducer;

public class CouponStatReducer extends Reducer<Text, Text, Text, Text> {
    
    @Override
    protected void reduce(Text key, Iterable<Text> values, Context context) 
            throws IOException, InterruptedException {
        
        // 初始化计数器：线下负样本、线下普通消费、线下正样本、线上负样本、线上普通消费、线上正样本
        long offlineNegative = 0;
        long offlineNormal = 0;
        long offlinePositive = 0;
        long onlineNegative = 0;
        long onlineNormal = 0;
        long onlinePositive = 0;
        
        // 统计各类型数量
        for (Text value : values) {
            String type = value.toString();
            
            if (type.equals("offline_negative")) {
                offlineNegative++;
            } else if (type.equals("offline_normal")) {
                offlineNormal++;
            } else if (type.equals("offline_positive")) {
                offlinePositive++;
            } else if (type.equals("online_negative")) {
                onlineNegative++;
            } else if (type.equals("online_normal")) {
                onlineNormal++;
            } else if (type.equals("online_positive")) {
                onlinePositive++;
            }
        }
        
        // 输出线下统计结果（如果有数据）
        if (offlineNegative + offlineNormal + offlinePositive > 0) {
            String offlineResult = String.format("offline\t%d\t%d\t%d", 
                offlineNegative, offlineNormal, offlinePositive);
            context.write(key, new Text(offlineResult));
        }
        
        // 输出线上统计结果（如果有数据）
        if (onlineNegative + onlineNormal + onlinePositive > 0) {
            String onlineResult = String.format("online\t%d\t%d\t%d", 
                onlineNegative, onlineNormal, onlinePositive);
            context.write(key, new Text(onlineResult));
        }
    }
}
