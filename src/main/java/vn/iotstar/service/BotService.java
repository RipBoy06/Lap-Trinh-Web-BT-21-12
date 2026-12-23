package vn.iotstar.service;

import org.springframework.stereotype.Service;

import java.text.Normalizer;
import java.util.Locale;

@Service
public class BotService {

    public boolean isRequestingHuman(String text) {
        String normalized = normalize(text);
        return containsAny(normalized,
                "nhan vien", "nguoi that", "tu van vien", "ho tro truc tiep",
                "gap admin", "admin", "agent", "live chat", "support", "chuyen may",
                "khong giai quyet duoc", "khieu nai", "buc xuc");
    }

    public String generateReply(String customerMessage) {
        String q = normalize(customerMessage);

        if (containsAny(q, "chao", "hello", "hi", "xin chao", "alo")) {
            return "Chào bạn! Mình là **Trợ lý tự động**. Mình có thể giúp bạn về:\n"
                    + "• Kiểm tra đơn hàng\n"
                    + "• Phí & thời gian giao hàng\n"
                    + "• Chính sách đổi trả & bảo hành\n"
                    + "• Phương thức thanh toán\n"
                    + "• Khuyến mãi hiện tại\n"
                    + "Hoặc bấm **\"Gặp nhân viên\"** để được hỗ trợ trực tiếp nhé!";
        }

        if (containsAny(q, "don hang", "kiem tra don", "van don", "trang thai", "ma don", "ship")) {
            if (containsAny(q, "phi", "gia ship", "bao nhieu", "thoi gian", "may ngay", "giao hang")) {
                return "🚚 **Thông tin giao hàng:**\n"
                        + "• Nội thành TP.HCM / Hà Nội: **1 – 2 ngày** (phí 20.000đ)\n"
                        + "• Tỉnh thành khác: **3 – 5 ngày** (phí 30.000đ)\n"
                        + "• **Miễn phí vận chuyển** cho đơn từ **500.000đ**.";
            }
            return "📦 Để kiểm tra đơn hàng, bạn vui lòng cung cấp **mã đơn hàng** (ví dụ `#1024`).\n"
                    + "Đơn hàng thường được xử lý trong 24h. Nếu cần kiểm tra chi tiết trên hệ thống, hãy bấm **\"Gặp nhân viên\"** nhé!";
        }

        if (containsAny(q, "doi tra", "hoan tien", "bao hanh", "loi", "hong", "tra hang")) {
            return "🔄 **Chính sách đổi trả & bảo hành:**\n"
                    + "• Đổi trả miễn phí trong **7 ngày** nếu sản phẩm lỗi từ nhà sản xuất hoặc sai mẫu.\n"
                    + "• Bảo hành chính hãng **12 tháng** (cần giữ hóa đơn/mã đơn hàng).\n"
                    + "Bạn muốn tạo yêu cầu đổi trả? Bấm **\"Gặp nhân viên\"** để được xử lý ngay.";
        }

        if (containsAny(q, "thanh toan", "chuyen khoan", "cod", "momo", "vnpay", "the", "tra gop")) {
            return "💳 **Phương thức thanh toán hỗ trợ:**\n"
                    + "• Thanh toán khi nhận hàng (**COD**)\n"
                    + "• Chuyển khoản ngân hàng (VietQR)\n"
                    + "• Ví điện tử **MoMo / ZaloPay / VNPay**\n"
                    + "• Thẻ Visa / MasterCard.";
        }

        if (containsAny(q, "khuyen mai", "giam gia", "voucher", "ma giam", "sale", "uu dai")) {
            return "🎁 **Ưu đãi đang diễn ra:**\n"
                    + "• Nhập mã **WELCOME10** giảm 10% (tối đa 50.000đ) cho đơn đầu tiên.\n"
                    + "• **Freeship** toàn quốc cho đơn hàng từ 500.000đ.";
        }

        if (containsAny(q, "tai khoan", "mat khau", "dang nhap", "dang ky", "otp")) {
            return "🔐 Nếu bạn quên mật khẩu hoặc không nhận được OTP:\n"
                    + "• Kiểm tra mục **Spam / Thư rác** trong email.\n"
                    + "• Chọn **\"Quên mật khẩu\"** ở trang đăng nhập để đặt lại.\n"
                    + "Cần mở khóa tài khoản? Vui lòng bấm **\"Gặp nhân viên\"**.";
        }

        if (containsAny(q, "gio lam", "mo cua", "lien he", "hotline", "dia chi", "so dien thoai")) {
            return "🕒 **Thông tin liên hệ:**\n"
                    + "• Giờ hỗ trợ: **08:00 – 22:00** (Thứ 2 – Chủ nhật)\n"
                    + "• Hotline: **1900 1234**\n"
                    + "• Email: **support@example.vn**";
        }

        if (containsAny(q, "cam on", "thanks", "thank", "ok", "tuyet")) {
            return "Rất vui được hỗ trợ bạn! Nếu còn câu hỏi nào khác, bạn cứ nhắn mình hoặc chọn **\"Gặp nhân viên\"** nhé.";
        }

        return "Mình chưa hiểu rõ yêu cầu **\"" + customerMessage + "\"**.\n"
                + "Bạn có thể chọn nhanh chủ đề gợi ý bên dưới, hoặc bấm **\"Gặp nhân viên\"** để nhân viên thật hỗ trợ trực tiếp ngay!";
    }

    private boolean containsAny(String source, String... keywords) {
        for (String kw : keywords) {
            if (source.contains(kw)) {
                return true;
            }
        }
        return false;
    }

    private String normalize(String input) {
        if (input == null) return "";
        String lower = input.toLowerCase(Locale.ROOT).replace('đ', 'd');
        String decomposed = Normalizer.normalize(lower, Normalizer.Form.NFD);
        return decomposed.replaceAll("\\p{M}", "").trim();
    }
}
