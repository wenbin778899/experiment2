import java.io.IOException;
import java.util.HashSet;
import java.util.Set;
import org.apache.hadoop.io.Text;
import org.apache.hadoop.mapreduce.Reducer;

public class DistanceStatReducer extends Reducer<Text, Text, Text, Text> {
    
    @Override
    protected void reduce(Text key, Iterable<Text> values, Context context) 
            throws IOException, InterruptedException {
        
        // 解析复合键: Merchant_id_Distance
        String keyString = key.toString();
        int lastUnderscoreIndex = keyString.lastIndexOf('_');
        
        if (lastUnderscoreIndex == -1) {
            return;
        }
        
        String merchantId = keyString.substring(0, lastUnderscoreIndex);
        String distance = keyString.substring(lastUnderscoreIndex + 1);
        
        // 使用HashSet来统计唯一用户数（活跃消费者人数）
        Set<String> uniqueUsers = new HashSet<>();
        
        for (Text value : values) {
            uniqueUsers.add(value.toString());
        }
        
        // 输出格式: Merchant_id TAB 距离=x的消费者人数
        String output = "距离" + distance + "的消费者人数: " + uniqueUsers.size();
        context.write(new Text(merchantId), new Text(output));
    }
}
