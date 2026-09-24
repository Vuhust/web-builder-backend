package com.sitebuilder.backend.service.templates;

import static com.sitebuilder.backend.service.templates.TemplatePuck.*;

/** Layout recipes used by commercial template niches. */
public final class TemplateLayouts {

  private TemplateLayouts() {}

  public record Theme(String primary, String accent, String font) {}

  public record Def(
      String slug, String name, String description, Theme theme, String snapshot) {}

  /** Conversion landing: Home + #sections (features, pricing, reviews, FAQ, contact). */
  public static String landingOnePage(Copy c) {
    TemplatePuck.resetIds();
    String home =
        doc(
            "Trang chủ",
            banner(c.promo, c.promoCta, "#bang-gia", "brand"),
            hero(c.heroTitle, c.brand, c.heroDesc, "center", c.primaryCta, "#tinh-nang"),
            trust(
                "Cam kết",
                "Phản hồi",
                c.trust1,
                "Đối tác",
                c.trust2,
                "Đánh giá",
                c.trust3,
                "Hỗ trợ",
                c.trust4),
            logoCloud("Được tin dùng bởi", c.logos),
            stats(c.statLabels),
            cta(c.midCtaTitle, c.midCtaDesc, c.primaryCta, "#lien-he"));

    String features =
        doc(
            "Tính năng",
            featureGrid("Vì sao chọn " + c.brand, c.featureIntro, "3", c.features),
            featureSplit(
                "Giải pháp",
                c.splitTitle,
                c.splitBody,
                "right",
                c.primaryCta,
                "#bang-gia"),
            steps("Cách bắt đầu", "Ba bước rõ ràng", c.steps));

    String pricingDoc =
        doc(
            "Bảng giá",
            pricing("Bảng giá minh bạch", c.pricingIntro, c.plans),
            iconList("Bao gồm trong mọi gói", c.includes));

    String reviewsDoc =
        doc(
            "Đánh giá",
            testimonials("Khách hàng nói gì", c.reviews),
            quote(c.quote, c.quoteAuthor, c.quoteRole));

    String faqDoc = doc("FAQ", faq("Câu hỏi thường gặp", c.faq));

    String contactDoc =
        doc(
            "Liên hệ",
            contactBlock(
                "Liên hệ " + c.brand,
                c.address,
                c.phone,
                c.email,
                c.hours),
            contactForm("Gửi yêu cầu", "Đội ngũ phản hồi trong giờ làm việc."),
            newsletter("Nhận tin mới", "Ưu đãi & cập nhật sản phẩm."),
            social("Theo dõi", "Facebook", "#", "Zalo", "#", "YouTube", "#"),
            footer(c.brand, c.footerBlurb, "© 2026 " + c.brand + ". All rights reserved."));

    return snapshot(
        pageEntry("home", "Trang chủ", "Trang chủ", true, false, 10, home),
        pageEntry("tinh-nang", "Tính năng", "Tính năng", false, true, 20, features),
        pageEntry("bang-gia", "Bảng giá", "Bảng giá", false, true, 30, pricingDoc),
        pageEntry("danh-gia", "Đánh giá", "Đánh giá", false, true, 40, reviewsDoc),
        pageEntry("faq", "FAQ", "FAQ", false, true, 50, faqDoc),
        pageEntry("lien-he", "Liên hệ", "Liên hệ", false, true, 60, contactDoc));
  }

  /** Shop / product catalog style one-page. */
  public static String shopOnePage(Copy c) {
    TemplatePuck.resetIds();
    String home =
        doc(
            "Trang chủ",
            banner(c.promo, "Xem ngay", "#san-pham", "soft"),
            hero(c.heroTitle, c.brand, c.heroDesc, "left", "Mua ngay", "#san-pham"),
            trust("Mua sắm an tâm", "Đổi trả", "7 ngày", "Ship", "Toàn quốc", "COD", "Có", "CSKH", "Zalo"),
            products("Bán chạy", c.featureIntro, c.products),
            logoCloud("Thương hiệu đồng hành", c.logos));

    String catalog =
        doc(
            "Sản phẩm",
            products("Danh mục nổi bật", "Thêm ảnh & giá thật trong Builder.", c.products),
            gallery("Hình ảnh cửa hàng", "3", 6),
            featureGrid("Vì sao mua tại đây", c.featureIntro, "3", c.features));

    String offer =
        doc(
            "Ưu đãi",
            pricing("Gói / Combo", c.pricingIntro, c.plans),
            testimonials("Review khách hàng", c.reviews));

    String contact =
        doc(
            "Liên hệ",
            contactBlock("Cửa hàng " + c.brand, c.address, c.phone, c.email, c.hours),
            contactForm("Đặt hàng / tư vấn", "Để lại SĐT — shop gọi xác nhận."),
            footer(c.brand, c.footerBlurb, "© 2026 " + c.brand));

    return snapshot(
        pageEntry("home", "Trang chủ", "Trang chủ", true, false, 10, home),
        pageEntry("san-pham", "Sản phẩm", "Sản phẩm", false, true, 20, catalog),
        pageEntry("uu-dai", "Ưu đãi", "Ưu đãi", false, true, 30, offer),
        pageEntry("lien-he", "Liên hệ", "Liên hệ", false, true, 40, contact));
  }

  /** Multi-page corporate / services. */
  public static String corpMulti(Copy c) {
    TemplatePuck.resetIds();
    String home =
        doc(
            "Trang chủ",
            hero(c.heroTitle, c.brand, c.heroDesc, "center", "Nhận tư vấn", "/p/lien-he"),
            stats(c.statLabels),
            featureGrid("Lĩnh vực dịch vụ", c.featureIntro, "3", c.features),
            steps("Quy trình làm việc", "Minh bạch từng giai đoạn", c.steps),
            testimonials("Khách hàng tiêu biểu", c.reviews),
            cta("Sẵn sàng bắt đầu?", c.midCtaDesc, "Liên hệ ngay", "/p/lien-he"),
            footer(c.brand, c.footerBlurb, "© 2026 " + c.brand));

    String about =
        doc(
            "Giới thiệu",
            hero("Về " + c.brand, c.brand, c.splitBody, "left", "Xem dịch vụ", "/p/dich-vu"),
            heading("Sứ mệnh", "h2"),
            text(c.mission),
            heading("Tầm nhìn", "h2"),
            text(c.vision),
            team("Đội ngũ", "Những người đồng hành cùng bạn.", c.team),
            timeline("Hành trình", c.timeline));

    String services =
        doc(
            "Dịch vụ",
            hero("Danh mục dịch vụ", c.brand, c.pricingIntro, "center", "Báo giá", "/p/lien-he"),
            featureGrid("Chi tiết dịch vụ", c.featureIntro, "3", c.features),
            pricing("Gói dịch vụ", "Linh hoạt theo nhu cầu.", c.plans),
            faq("Câu hỏi thường gặp", c.faq),
            cta("Cần báo giá chi tiết?", "Phản hồi trong 1 ngày làm việc.", "Liên hệ", "/p/lien-he"));

    String contact =
        doc(
            "Liên hệ",
            hero("Liên hệ", c.hours, c.phone + " · " + c.email, "center", "Gọi ngay", "tel:" + c.phone.replaceAll("\\s", "")),
            contactBlock("Thông tin " + c.brand, c.address, c.phone, c.email, c.hours),
            contactForm("Gửi yêu cầu", "Họ tên · SĐT · Nhu cầu"),
            social("Kênh liên hệ", "Facebook", "#", "Zalo", "#"));

    return snapshot(
        pageEntry("home", "Trang chủ", "Trang chủ", true, false, 10, home),
        pageEntry("gioi-thieu", "Giới thiệu", "Giới thiệu", false, false, 20, about),
        pageEntry("dich-vu", "Dịch vụ", "Dịch vụ", false, false, 30, services),
        pageEntry("lien-he", "Liên hệ", "Liên hệ", false, false, 40, contact));
  }

  /** Portfolio / creative. */
  public static String portfolio(Copy c) {
    TemplatePuck.resetIds();
    String home =
        doc(
            "Trang chủ",
            hero(c.heroTitle, c.brand, c.heroDesc, "left", "Xem dự án", "#du-an"),
            gallery("Selected work", "3", 6),
            featureGrid("Chuyên môn", c.featureIntro, "3", c.features),
            testimonials("Khách hàng", c.reviews),
            cta("Có dự án mới?", c.midCtaDesc, "Liên hệ", "#lien-he"));

    String work =
        doc(
            "Dự án",
            gallery("Thư viện dự án", "3", 9),
            featureSplit("Case study", c.splitTitle, c.splitBody, "left", "Inbox", "#lien-he"),
            steps("Cách hợp tác", "", c.steps));

    String about =
        doc(
            "Về tôi",
            team(c.brand, c.featureIntro, c.team),
            timeline("Timeline", c.timeline),
            quote(c.quote, c.quoteAuthor, c.quoteRole));

    String contact =
        doc(
            "Liên hệ",
            contactForm("Bắt đầu dự án", "Mô tả ngắn brief của bạn."),
            contactBlock("Liên hệ", c.address, c.phone, c.email, c.hours),
            social("Social", "Instagram", "#", "Behance", "#", "LinkedIn", "#"),
            footer(c.brand, c.footerBlurb, "© 2026 " + c.brand));

    return snapshot(
        pageEntry("home", "Trang chủ", "Trang chủ", true, false, 10, home),
        pageEntry("du-an", "Dự án", "Dự án", false, true, 20, work),
        pageEntry("ve-toi", "Về tôi", "Về tôi", false, true, 30, about),
        pageEntry("lien-he", "Liên hệ", "Liên hệ", false, true, 40, contact));
  }

  /** Minimal blank starter (still usable). */
  public static String minimal(Copy c) {
    TemplatePuck.resetIds();
    String home =
        doc(
            c.brand,
            hero(c.heroTitle, c.brand, c.heroDesc, "center", c.primaryCta, "#noi-dung"),
            text(c.splitBody));
    String body =
        doc(
            "Nội dung",
            heading("Bắt đầu viết", "h2"),
            text("Thêm block Custom module trong Builder: Features, Pricing, FAQ, Contact…"),
            cta("Sẵn sàng?", "Kéo thả module và chỉnh nội dung thật.", "Thêm section", "#"));
    return snapshot(
        pageEntry("home", "Trang chủ", "Trang chủ", true, false, 10, home),
        pageEntry("noi-dung", "Nội dung", "Nội dung", false, true, 20, body));
  }

  /** Niche copy bag — filled per template. */
  public static final class Copy {
    public String brand = "Brand";
    public String heroTitle = "Tiêu đề hero";
    public String heroDesc = "Mô tả ngắn lợi ích chính.";
    public String promo = "Ưu đãi tháng này";
    public String promoCta = "Xem ngay";
    public String primaryCta = "Bắt đầu";
    public String featureIntro = "Điểm khác biệt rõ ràng.";
    public String splitTitle = "Một khung hình — một thông điệp";
    public String splitBody = "Mô tả lợi ích kèm hình minh họa trong Builder.";
    public String pricingIntro = "Chọn gói phù hợp ngân sách.";
    public String midCtaTitle = "Sẵn sàng chưa?";
    public String midCtaDesc = "Đội ngũ hỗ trợ bạn triển khai nhanh.";
    public String quote = "Trải nghiệm vượt kỳ vọng.";
    public String quoteAuthor = "Khách hàng";
    public String quoteRole = "CEO";
    public String address = "123 Nguyễn Huệ, Quận 1, TP.HCM";
    public String phone = "0900 000 000";
    public String email = "hello@example.com";
    public String hours = "T2–T6: 9:00–18:00\\nT7: 9:00–12:00";
    public String footerBlurb = "Website mẫu — thay nội dung thật trong Builder.";
    public String mission = "Mang lại giá trị thực tiễn cho khách hàng.";
    public String vision = "Trở thành đối tác tin cậy trong lĩnh vực của mình.";
    public String trust1 = "24h";
    public String trust2 = "50+";
    public String trust3 = "4.9/5";
    public String trust4 = "Zalo";
    public String[] logos = {"Alpha", "Beta", "Gamma", "Delta", "Echo"};
    public String[] statLabels = {"Khách hàng", "1.2k+", "Dự án", "480", "Năm", "8+", "Đối tác", "60+"};
    public String[] features = {
      "⚡", "Nhanh", "Triển khai gọn, ít ma sát.",
      "🎯", "Rõ ràng", "Thông điệp và CTA tập trung chuyển đổi.",
      "📱", "Mobile", "Bố cục đẹp trên điện thoại."
    };
    public String[] steps = {
      "Khảo sát", "Nắm nhu cầu và mục tiêu.",
      "Triển khai", "Thiết kế / cấu hình / nội dung.",
      "Bàn giao", "Vận hành và hỗ trợ sau."
    };
    public String[] reviews = {
      "Minh Anh", "Founder", "Dễ dùng, chỉnh nội dung nhanh.",
      "Hoàng Long", "Marketing", "Nhìn chuyên nghiệp ngay từ template."
    };
    public String[] faq = {
      "Tôi sửa nội dung thế nào?", "Vào Admin → Pages → Edit (Builder).",
      "Có one-page không?", "Có — section gắn Home với menu #slug.",
      "Đổi màu/font?", "Sites → Colors & font, hoặc Style trang trong Builder."
    };
    public String[] includes = {"Hỗ trợ setup", "Theme sẵn", "Module phổ biến", "Preview live"};
    public String[] team = {
      "Lan Phương", "Lead", "Phụ trách sản phẩm & chất lượng.",
      "Quốc Bảo", "Design", "Thiết kế trải nghiệm & visual.",
      "Thu Hà", "CSKH", "Đồng hành khách hàng mỗi ngày."
    };
    public String[] timeline = {
      "2020", "Khởi đầu", "Ra mắt dịch vụ đầu tiên.",
      "2023", "Mở rộng", "Phục vụ nhiều tỉnh thành.",
      "2026", "Tối ưu", "Chuẩn hóa quy trình & website."
    };
    public Plan[] plans = {
      new Plan("Starter", "0đ", "/tháng", "Dùng thử", "1 site\\nTemplate cơ bản\\nEmail support", "Chọn", "#lien-he", false),
      new Plan("Pro", "299k", "/tháng", "Phổ biến", "Không giới hạn trang\\nTheme\\nƯu tiên hỗ trợ", "Chọn Pro", "#lien-he", true),
      new Plan("Business", "Liên hệ", "", "Doanh nghiệp", "Nhiều site\\nSSO\\nSLA", "Liên hệ", "#lien-he", false)
    };
    public Product[] products = {
      new Product("Sản phẩm A", "199.000đ", "Mô tả ngắn bán chạy.", "#"),
      new Product("Sản phẩm B", "349.000đ", "Gợi ý combo / nâng cấp.", "#"),
      new Product("Sản phẩm C", "499.000đ", "Phiên bản cao cấp.", "#")
    };
  }
}
