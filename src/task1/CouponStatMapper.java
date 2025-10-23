import java.io.IOException;
import org.apache.hadoop.io.LongWritable;
import org.apache.hadoop.io.Text;
import org.apache.hadoop.mapreduce.Mapper;
import org.apache.hadoop.mapreduce.lib.input.FileSplit;

public class CouponStatMapper extends Mapper<LongWritable, Text, Text, Text> {
    
    @Override
    protected void map(LongWritable key, Text value, Context context) 
            throws IOException, InterruptedException {
        
        // 跳过表头
        String line = value.toString();
        if (line.startsWith("User_id")) {
            return;
        }
        
        // 获取文件名，判断是线上还是线下数据
        FileSplit fileSplit = (FileSplit) context.getInputSplit();
        String fileName = fileSplit.getPath().getName();
        boolean isOnline = fileName.contains("online");
        
        String[] fields = line.split(",", -1);
        
        if (isOnline) {
            // 线上数据处理
            if (fields.length >= 7) {
                String merchantId = fields[1];
                String action = fields[2];
                String couponId = fields[3];
                String dateReceived = fields[5];
                String date = fields[6];
                
                // 只处理Action=1(购买)或Action=2(领取优惠券)的记录
                if (action.equals("1") || action.equals("2")) {
                    String type = classifyRecord(couponId, dateReceived, date);
                    if (type != null) {
                        // 输出格式: <Merchant_id, online_type>
                        context.write(new Text(merchantId), new Text("online_" + type));
                    }
                }
            }
        } else {
            // 线下数据处理
            if (fields.length >= 7) {
                String merchantId = fields[1];
                String couponId = fields[2];
                String dateReceived = fields[5];
                String date = fields[6];
                
                String type = classifyRecord(couponId, dateReceived, date);
                if (type != null) {
                    // 输出格式: <Merchant_id, offline_type>
                    context.write(new Text(merchantId), new Text("offline_" + type));
                }
            }
        }
    }
    
    /**
     * 分类记录类型
     * @return "negative" - 负样本（领取未使用）
     *         "normal" - 普通消费（未领取直接消费）
     *         "positive" - 正样本（领取并使用）
     *         null - 不属于以上三种情况
     */
    private String classifyRecord(String couponId, String dateReceived, String date) {
        boolean hasCoupon = !couponId.equals("null") && !couponId.isEmpty();
        boolean hasReceived = !dateReceived.equals("null") && !dateReceived.isEmpty();
        boolean hasDate = !date.equals("null") && !date.isEmpty();
        
        if (hasReceived && hasCoupon && !hasDate) {
            // 领取优惠券未使用
            return "negative";
        } else if (!hasReceived && !hasCoupon && hasDate) {
            // 未领取优惠券直接消费
            return "normal";
        } else if (hasReceived && hasCoupon && hasDate) {
            // 领取优惠券并使用
            return "positive";
        }
        
        return null;
    }
}
