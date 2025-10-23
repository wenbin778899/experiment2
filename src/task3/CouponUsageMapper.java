import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import org.apache.hadoop.io.LongWritable;
import org.apache.hadoop.io.Text;
import org.apache.hadoop.mapreduce.Mapper;

public class CouponUsageMapper extends Mapper<LongWritable, Text, Text, Text> {
    
    private SimpleDateFormat dateFormat = new SimpleDateFormat("yyyyMMdd");
    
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
            String couponId = fields[2];
            String dateReceived = fields[5];
            String date = fields[6];
            
            // 只处理优惠券被使用的情况：Coupon_id != null, Date_received != null, Date != null
            if (!couponId.equals("null") && !couponId.isEmpty() &&
                !dateReceived.equals("null") && !dateReceived.isEmpty() &&
                !date.equals("null") && !date.isEmpty()) {
                
                try {
                    // 计算日期间隔
                    Date receivedDate = dateFormat.parse(dateReceived);
                    Date usedDate = dateFormat.parse(date);
                    long diffInMillis = usedDate.getTime() - receivedDate.getTime();
                    long diffInDays = diffInMillis / (1000 * 60 * 60 * 24);
                    
                    // 输出格式: <Coupon_id, interval_days>
                    context.write(new Text(couponId), new Text(String.valueOf(diffInDays)));
                } catch (Exception e) {
                    // 日期解析失败，跳过此记录
                }
            }
        }
    }
}
