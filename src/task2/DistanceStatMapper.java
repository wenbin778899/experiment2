import java.io.IOException;
import org.apache.hadoop.io.LongWritable;
import org.apache.hadoop.io.Text;
import org.apache.hadoop.mapreduce.Mapper;

public class DistanceStatMapper extends Mapper<LongWritable, Text, Text, Text> {
    
    @Override
    protected void map(LongWritable key, Text value, Context context) 
            throws IOException, InterruptedException {
        
        // 跳过表头
        String line = value.toString();
        if (line.startsWith("User_id")) {
            return;
        }
        
        String[] fields = line.split(",", -1);
        
        // 线下数据格式: User_id,Merchant_id,Coupon_id,Discount_rate,Distance,Date_received,Date
        if (fields.length >= 7) {
            String userId = fields[0];
            String merchantId = fields[1];
            String distance = fields[4];
            
            // 过滤掉Distance为null的记录
            if (!distance.equals("null") && !distance.isEmpty()) {
                // 输出格式: <Merchant_id_Distance, User_id>
                // 使用复合键来确保每个商家-距离组合的唯一用户
                String compositeKey = merchantId + "_" + distance;
                context.write(new Text(compositeKey), new Text(userId));
            }
        }
    }
}
