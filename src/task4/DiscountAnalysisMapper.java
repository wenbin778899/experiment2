import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import org.apache.hadoop.io.LongWritable;
import org.apache.hadoop.io.Text;
import org.apache.hadoop.mapreduce.Mapper;

public class DiscountAnalysisMapper extends Mapper<LongWritable, Text, Text, Text> {
    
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
            String discountRate = fields[3];
            String dateReceived = fields[5];
            String date = fields[6];
            
            // 只处理领取了优惠券的记录
            if (!couponId.equals("null") && !couponId.isEmpty() &&
                !dateReceived.equals("null") && !dateReceived.isEmpty()) {
                
                // 计算折扣力度分类
                String discountCategory = categorizeDiscount(discountRate);
                
                if (discountCategory != null) {
                    // 判断是否使用
                    boolean isUsed = !date.equals("null") && !date.isEmpty();
                    
                    if (isUsed) {
                        try {
                            // 计算使用间隔
                            Date receivedDate = dateFormat.parse(dateReceived);
                            Date usedDate = dateFormat.parse(date);
                            long diffInMillis = usedDate.getTime() - receivedDate.getTime();
                            long diffInDays = diffInMillis / (1000 * 60 * 60 * 24);
                            
                            // 输出: <折扣类别, used:interval>
                            context.write(new Text(discountCategory), 
                                        new Text("used:" + diffInDays));
                        } catch (Exception e) {
                            // 日期解析失败，只统计使用情况
                            context.write(new Text(discountCategory), new Text("used:0"));
                        }
                    } else {
                        // 未使用
                        context.write(new Text(discountCategory), new Text("unused"));
                    }
                }
            }
        }
    }
    
    /**
     * 将折扣率分类
     * @param discountRate 折扣率字符串，格式如 "0.9", "150:20", "200:20:00"
     * @return 折扣类别
     */
    private String categorizeDiscount(String discountRate) {
        if (discountRate == null || discountRate.equals("null") || discountRate.isEmpty()) {
            return null;
        }
        
        try {
            if (discountRate.contains(":")) {
                // 满减类型，如 "150:20" 表示满150减20
                String[] parts = discountRate.split(":");
                if (parts.length >= 2) {
                    double full = Double.parseDouble(parts[0]);
                    double reduce = Double.parseDouble(parts[1]);
                    double actualRate = (full - reduce) / full;
                    return getDiscountRange(actualRate);
                }
            } else {
                // 直接折扣，如 "0.9" 表示9折
                double rate = Double.parseDouble(discountRate);
                return getDiscountRange(rate);
            }
        } catch (Exception e) {
            // 解析失败
        }
        
        return null;
    }
    
    /**
     * 将折扣率划分到区间
     */
    private String getDiscountRange(double rate) {
        if (rate >= 0.9) {
            return "1_微折扣(90%以上)";
        } else if (rate >= 0.8) {
            return "2_小折扣(80%-90%)";
        } else if (rate >= 0.7) {
            return "3_中折扣(70%-80%)";
        } else if (rate >= 0.5) {
            return "4_大折扣(50%-70%)";
        } else {
            return "5_超大折扣(50%以下)";
        }
    }
}
