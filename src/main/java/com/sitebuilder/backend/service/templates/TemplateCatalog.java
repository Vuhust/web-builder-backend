package com.sitebuilder.backend.service.templates;

import com.sitebuilder.backend.service.templates.TemplateLayouts.Copy;
import com.sitebuilder.backend.service.templates.TemplateLayouts.Def;
import com.sitebuilder.backend.service.templates.TemplateLayouts.Theme;
import com.sitebuilder.backend.service.templates.TemplatePuck.Plan;
import com.sitebuilder.backend.service.templates.TemplatePuck.Product;
import com.sitebuilder.backend.service.templates.TemplateLayoutForms.Form;
import com.sitebuilder.backend.web.dto.Dtos.SiteTheme;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * One published template per layout form ({@link TemplateLayoutForms.Form}) — 29 total.
 */
public final class TemplateCatalog {

  private TemplateCatalog() {}

  private static final Map<String, Theme> THEMES = new LinkedHashMap<>();
  private static final Map<String, Form> FORMS = new LinkedHashMap<>();
  private static final List<Def> ALL = new ArrayList<>();

  static {
    add("saas-b2b", "SaaS One-page", "Form SaaS: 6 section anchor (features, pricing, FAQ…).", theme("#0f172a", "#38bdf8", "inter"), Form.SAAS_ONEPAGE, saasB2b());
    add("saas-ai", "SaaS Demo Split", "Form SaaS: pros/cons + pricing section riêng.", theme("#111827", "#a78bfa", "space-grotesk"), Form.SAAS_DEMO_SPLIT, saasAi());
    add("app-mobile", "App Landing", "Form app: gallery screenshot + trang tải app.", theme("#4c1d95", "#22d3ee", "space-grotesk"), Form.APP_MOBILE, appMobile());
    add("startup-pitch", "Startup Scroll", "Form startup: 1 trang scroll dài (waitlist + roadmap).", theme("#0c4a6e", "#f97316", "inter"), Form.STARTUP_SINGLE_SCROLL, startupPitch());
    add("devtools", "Developer Docs", "Form devtools: API logos + steps + pricing.", theme("#18181b", "#84cc16", "space-grotesk"), Form.DEVTOOLS_DOCS, devTools());

    add("two-column-shop", "Shop Grid", "Form shop: sản phẩm trên fold + catalog.", theme("#db2777", "#0ea5e9", "dm-sans"), Form.SHOP_GRID_FIRST, fashionShop());
    add("shop-beauty", "Shop Lookbook", "Form lookbook: quote + gallery + newsletter.", theme("#9d174d", "#f9a8d4", "dm-sans"), Form.SHOP_LOOKBOOK, beauty());

    add("restaurant-fine", "Restaurant Menu", "Form nhà hàng: menu + đặt bàn + gallery.", theme("#1c1917", "#b45309", "playfair"), Form.RESTAURANT_MENU, restaurant());
    add("cafe-local", "Café Menu", "Form café: menu ngắn + gallery.", theme("#78350f", "#fcd34d", "dm-sans"), Form.CAFE_MENU, cafe());

    add("business-corp", "Corp Multi-page", "Form corp 4 trang: Home · Giới thiệu · Dịch vụ · Liên hệ.", theme("#0f766e", "#ea580c", "be-vietnam"), Form.CORP_MULTI, saoViet());
    add("agency-marketing", "Corp Trust", "Form corp B2B: stats/steps, không bảng giá.", theme("#1d4ed8", "#fbbf24", "dm-sans"), Form.CORP_TRUST, agencyMarketing());
    add("law-firm", "Law Professional", "Form luật: timeline + team, không pricing.", theme("#1e293b", "#94a3b8", "merriweather"), Form.LAW_PROFESSIONAL, law());

    add("agency-creative", "Creative Agency", "Form agency: dự án + gói DV + brief.", theme("#be123c", "#fb7185", "playfair"), Form.AGENCY_CREATIVE, agencyCreative());
    add("portfolio-designer", "Portfolio Gallery", "Form portfolio: gallery work-first.", theme("#111827", "#e11d48", "space-grotesk"), Form.PORTFOLIO_GALLERY, designerPf());
    add("portfolio-photo", "Photo Portfolio", "Form photo: gallery full-width, ít chữ.", theme("#1c1917", "#d6d3d1", "merriweather"), Form.PORTFOLIO_PHOTO, photoPf());

    add("event-conference", "Conference", "Form hội thảo: vé + speakers + sponsors.", theme("#312e81", "#a5b4fc", "inter"), Form.EVENT_CONFERENCE, conference());
    add("event-wedding", "Wedding Planner", "Form wedding: quote + packages + gallery.", theme("#9d174d", "#fbcfe8", "playfair"), Form.EVENT_WEDDING, wedding());

    add("education-course", "Online Course", "Form khóa học: curriculum + học phí.", theme("#5b21b6", "#c4b5fd", "space-grotesk"), Form.COURSE_ONLINE, course());
    add("hotel-boutique", "Hotel Resort", "Form khách sạn: phòng + gallery + đặt phòng.", theme("#0f766e", "#99f6e4", "merriweather"), Form.HOTEL_RESORT, hotel());
    add("travel-agency", "Travel Tours", "Form du lịch: tour packages + gallery.", theme("#0369a1", "#38bdf8", "be-vietnam"), Form.TRAVEL_TOURS, travel());

    add("clinic-dental", "Clinic Booking", "Form phòng khám: đặt lịch + dịch vụ.", theme("#0e7490", "#67e8f9", "inter"), Form.CLINIC_BOOKING, dental());
    add("spa-wellness", "Spa Menu", "Form spa: bảng dịch vụ + gallery + đặt lịch.", theme("#4a044e", "#e879f9", "playfair"), Form.SPA_MENU, spa());
    add("fitness-gym", "Gym Membership", "Form gym: membership + lịch tập.", theme("#7f1d1d", "#f97316", "space-grotesk"), Form.GYM_MEMBERSHIP, gym());

    add("realtor-personal", "Real Estate Listings", "Form BĐS: listing cards + gallery.", theme("#155e75", "#67e8f9", "inter"), Form.REALESTATE_LISTINGS, realtor());
    add("auto-dealer", "Auto Showroom", "Form showroom: inventory + trả góp.", theme("#111827", "#ef4444", "inter"), Form.AUTO_SHOWROOM, auto());

    add("nonprofit-charity", "Nonprofit", "Form từ thiện: impact + quyên góp.", theme("#14532d", "#86efac", "merriweather"), Form.NONPROFIT, charity());
    add("personal-coach", "Personal Coach", "Form coach: programs + discovery call.", theme("#4c1d95", "#c4b5fd", "dm-sans"), Form.COACH_PERSONAL, coach());

    add("minimal-blank", "Minimal", "Form tối giản: hero + 1 section.", theme("#334155", "#64748b", "inter"), Form.MINIMAL, minimalCopy());
    add("blog-magazine", "Magazine Editorial", "Form tạp chí: bài viết + subscribe.", theme("#18181b", "#a1a1aa", "merriweather"), Form.MAGAZINE_EDITORIAL, magazine());
  }

  public static List<Def> all() {
    return List.copyOf(ALL);
  }

  public static SiteTheme themeFor(String slug) {
    Theme t = THEMES.get(slug);
    if (t == null) return SiteTheme.defaults();
    return SiteTheme.from(t.primary(), t.accent(), t.font());
  }

  public static Form formFor(String slug) {
    return FORMS.get(slug);
  }

  public static String formLabelFor(String slug) {
    Form form = FORMS.get(slug);
    return form == null ? "" : formLabel(form);
  }

  public static String formLabel(Form form) {
    return switch (form) {
      case SAAS_ONEPAGE -> "SaaS one-page";
      case SAAS_DEMO_SPLIT -> "SaaS demo split";
      case APP_MOBILE -> "App landing";
      case STARTUP_SINGLE_SCROLL -> "Startup scroll";
      case SHOP_GRID_FIRST -> "Shop grid";
      case SHOP_LOOKBOOK -> "Shop lookbook";
      case RESTAURANT_MENU -> "Restaurant menu";
      case CAFE_MENU -> "Café menu";
      case CORP_MULTI -> "Corp multi-page";
      case CORP_TRUST -> "Corp trust";
      case LAW_PROFESSIONAL -> "Law firm";
      case PORTFOLIO_GALLERY -> "Portfolio gallery";
      case PORTFOLIO_PHOTO -> "Photo portfolio";
      case AGENCY_CREATIVE -> "Creative agency";
      case EVENT_CONFERENCE -> "Conference";
      case EVENT_WEDDING -> "Wedding";
      case NONPROFIT -> "Nonprofit";
      case REALESTATE_LISTINGS -> "Real estate";
      case SPA_MENU -> "Spa menu";
      case GYM_MEMBERSHIP -> "Gym membership";
      case COURSE_ONLINE -> "Online course";
      case HOTEL_RESORT -> "Hotel resort";
      case TRAVEL_TOURS -> "Travel tours";
      case AUTO_SHOWROOM -> "Auto showroom";
      case CLINIC_BOOKING -> "Clinic booking";
      case COACH_PERSONAL -> "Personal coach";
      case DEVTOOLS_DOCS -> "Developer docs";
      case MINIMAL -> "Minimal";
      case MAGAZINE_EDITORIAL -> "Magazine";
    };
  }

  private static void add(
      String slug, String name, String desc, Theme theme, Form form, Copy copy) {
    THEMES.put(slug, theme);
    FORMS.put(slug, form);
    ALL.add(new Def(slug, name, desc, theme, TemplateLayoutForms.build(form, copy)));
  }

  private static Theme theme(String p, String a, String f) {
    return new Theme(p, a, f);
  }

  private static Copy base(String brand, String hero, String desc) {
    Copy c = new Copy();
    c.brand = brand;
    c.heroTitle = hero;
    c.heroDesc = desc;
    c.email = "hello@" + brand.toLowerCase().replaceAll("[^a-z0-9]", "") + ".example";
    c.footerBlurb = brand + " — thay nội dung, ảnh và giá thật trong Builder.";
    return c;
  }

  private static Copy fashionShop() {
    Copy c = base("Two Column Shop", "Sản phẩm chọn lọc", "Bố cục shop gọn: bán chạy, ưu đãi, đặt hàng nhanh.");
    c.products = new Product[] {
      new Product("Áo linen", "399.000đ", "Form rộng, dễ phối.", "#"),
      new Product("Túi canvas", "259.000đ", "Hàng ngày / đi làm.", "#"),
      new Product("Sneaker", "890.000đ", "Êm chân cả ngày.", "#")
    };
    c.plans = new Plan[] {
      new Plan("Retail", "Giá lẻ", "", "Mua 1 món", "Ship 1–3 ngày\\nĐổi size 7 ngày", "Mua", "#san-pham", false),
      new Plan("Combo 2", "−15%", "", "Tiết kiệm", "Áp dụng SP chọn lọc\\nFreeship nội thành", "Lấy combo", "#uu-dai", true),
      new Plan("Wholesale", "Liên hệ", "", "Đại lý", "MOQ linh hoạt\\nHỗ trợ ảnh", "Inbox", "#lien-he", false)
    };
    return c;
  }

  private static Copy minimalCopy() {
    return base("Minimal", "Xin chào", "Khung tối giản — thêm Custom module theo ý bạn.");
  }

  private static Copy saoViet() {
    Copy c = base("Sao Việt", "Công ty TNHH Sao Việt", "Đồng hành doanh nghiệp từ tư vấn đến vận hành.");
    c.mission = "Mang giải pháp thực tiễn, đo lường được kết quả.";
    c.vision = "Đối tác tin cậy hàng đầu cho SME Việt Nam.";
    c.features = new String[] {
      "1", "Tư vấn chiến lược", "Khảo sát · roadmap · ngân sách.",
      "2", "Triển khai", "Đúng tiến độ · báo cáo định kỳ.",
      "3", "Vận hành", "Bảo trì · tối ưu KPI."
    };
    return c;
  }

  private static Copy saasB2b() {
    Copy c = base("Northflow", "Vận hành B2B gọn trong một dashboard", "CRM nhẹ + báo cáo — dành cho đội sales SME.");
    c.promo = "Dùng thử 14 ngày — không cần thẻ";
    c.plans = new Plan[] {
      new Plan("Free", "0đ", "", "1 user", "Pipeline cơ bản\\nEmail sync", "Bắt đầu", "#bang-gia", false),
      new Plan("Growth", "490k", "/tháng", "5 users", "Automation\\nBáo cáo\\nAPI", "Chọn Growth", "#bang-gia", true),
      new Plan("Enterprise", "Liên hệ", "", "Unlimited", "SSO\\nSLA\\nDedicated CSM", "Talk to sales", "#lien-he", false)
    };
    return c;
  }

  private static Copy saasAi() {
    Copy c = base("LumenAI", "AI viết nội dung marketing trong vài giây", "Brief → draft → chỉnh sửa. Phù hợp content team.");
    c.promo = "100 credit miễn phí khi đăng ký";
    c.features = new String[] {
      "🤖", "Generate", "Blog, ads, email theo tone brand.",
      "📚", "Brand kit", "Lưu giọng điệu & từ khóa cấm.",
      "🔗", "Export", "Copy hoặc đẩy CMS."
    };
    return c;
  }

  private static Copy appMobile() {
    Copy c = base("Pulse App", "Theo dõi sức khỏe mỗi ngày", "App iOS/Android — nhắc uống nước, ngủ, vận động.");
    c.primaryCta = "Tải app";
    c.promo = "Ra mắt v2 — đồng bộ Apple Health";
    return c;
  }

  private static Copy startupPitch() {
    Copy c = base("Orbit Labs", "Xây hạ tầng xanh cho thành phố thông minh", "Join waitlist — pilot Q4.");
    c.primaryCta = "Join waitlist";
    c.plans = new Plan[] {
      new Plan("Early", "Free", "", "Beta", "Truy cập sớm\\nFeedback call", "Join", "#lien-he", true),
      new Plan("Partner", "Pilot", "", "City / corp", "POC 90 ngày\\nSupport onsite", "Apply", "#lien-he", false),
      new Plan("Investor", "Deck", "", "Data room", "Metrics\\nRoadmap", "Request", "#lien-he", false)
    };
    return c;
  }

  private static Copy devTools() {
    Copy c = base("Shipkit API", "Ship tính năng nhanh hơn với API toolkit", "Auth, billing stubs, webhooks sẵn.");
    c.logos = new String[] {"Vercel", "AWS", "Cloudflare", "Stripe", "GitHub"};
    return c;
  }

  private static Copy agencyCreative() {
    Copy c = base("Atelier Hue", "Agency thiết kế thương hiệu & digital", "Brand system · Website · Campaign visual.");
    c.plans = new Plan[] {
      new Plan("Brand kit", "15tr", "", "Startup", "Logo\\nColor\\nType", "Brief", "#lien-he", false),
      new Plan("Website", "45tr", "", "SME", "Landing + 5 trang\\nCMS hướng dẫn", "Brief", "#lien-he", true),
      new Plan("Retainer", "Theo tháng", "", "Ongoing", "Design ops\\nPriority", "Talk", "#lien-he", false)
    };
    return c;
  }

  private static Copy agencyMarketing() {
    Copy c = base("Pulse Growth", "Agency tăng trưởng performance", "Ads · SEO · Content funnel.");
    c.features = new String[] {
      "📈", "Performance ads", "Meta/Google tối ưu CPA.",
      "🔍", "SEO", "Technical + content cluster.",
      "🎬", "Creative test", "A/B hook & landing."
    };
    return c;
  }

  private static Copy designerPf() {
    Copy c = base("Ngọc Design", "Product designer — B2B & fintech", "Case studies chọn lọc 2022–2026.");
    c.team = new String[] {"Ngọc", "Product Designer", "8 năm UX/UI · Ex-fintech."};
    return c;
  }

  private static Copy photoPf() {
    Copy c = base("Frame by An", "Nhiếp ảnh chân dung & sự kiện", "Booking studio / outdoor TP.HCM.");
    c.team = new String[] {"An", "Photographer", "Wedding · editorial · brand."};
    return c;
  }

  private static Copy beauty() {
    Copy c = base("Glow Lab", "Skincare sạch — giao nhanh", "Serum, kem dưỡng, set quà.");
    c.products = new Product[] {
      new Product("Serum C", "320.000đ", "Sáng da buổi sáng.", "#"),
      new Product("Night cream", "410.000đ", "Phục hồi ban đêm.", "#"),
      new Product("Set quà", "690.000đ", "Combo tiết kiệm.", "#")
    };
    return c;
  }

  private static Copy restaurant() {
    Copy c = base("Maison Vert", "Fine dining hiện đại Việt", "Tasting menu · private dining.");
    c.primaryCta = "Đặt bàn";
    c.promo = "Menu mùa mới — giữ chỗ trước 48h";
    return c;
  }

  private static Copy cafe() {
    Copy c = base("Góc Nhỏ Café", "Cà phê & bánh trong hẻm yên", "Specialty · brunch cuối tuần.");
    c.primaryCta = "Xem menu";
    return c;
  }

  private static Copy hotel() {
    Copy c = base("Harbor House", "Boutique hotel gần sông", "20 phòng · rooftop cafe.");
    c.features = new String[] {
      "🛏", "Phòng", "Deluxe / Suite / Family.",
      "🍽", "F&B", "Breakfast & rooftop.",
      "📍", "Vị trí", "5 phút tới trung tâm."
    };
    return c;
  }

  private static Copy travel() {
    Copy c = base("Wander VN", "Tour trong nước & châu Á", "Nhóm nhỏ · lịch linh hoạt.");
    c.plans = new Plan[] {
      new Plan("Đà Nẵng 3N2Đ", "3.9tr", "/người", "Bay + KS", "Hướng dẫn viên\\nĂn sáng", "Đặt tour", "#bang-gia", false),
      new Plan("Đà Lạt 2N1Đ", "2.4tr", "/người", "Xe + KS", "Check-in sống ảo\\nBBQ", "Đặt tour", "#bang-gia", true),
      new Plan("Custom", "Báo giá", "", "Riêng", "Lịch theo nhóm", "Inbox", "#lien-he", false)
    };
    return c;
  }

  private static Copy dental() {
    Copy c = base("Nha khoa An Tâm", "Nụ cười khỏe — chăm sóc toàn diện", "Niềng · implant · thẩm mỹ.");
    c.primaryCta = "Đặt lịch";
    return c;
  }

  private static Copy spa() {
    Copy c = base("Serene Spa", "Thư giãn & phục hồi cơ thể", "Massage · facial · day package.");
    c.plans = new Plan[] {
      new Plan("60'", "390k", "", "Massage", "Tinh dầu\\nTea", "Đặt", "#bang-gia", false),
      new Plan("90' Signature", "590k", "", "Best seller", "Body + facial mini", "Đặt", "#bang-gia", true),
      new Plan("Couple", "1.1tr", "", "2 người", "Room riêng", "Đặt", "#bang-gia", false)
    };
    return c;
  }

  private static Copy gym() {
    Copy c = base("Forge Gym", "Tập đúng — tiến bộ rõ", "Gym · PT · class group.");
    c.promo = "Tặng 7 ngày dùng thử";
    return c;
  }

  private static Copy law() {
    Copy c = base("Luật sư Đông Á", "Tư vấn pháp lý doanh nghiệp & dân sự", "Minh bạch phí · bảo mật.");
    c.features = new String[] {
      "📄", "Doanh nghiệp", "Thành lập · hợp đồng · M&A.",
      "🏠", "Dân sự", "Đất đai · thừa kế · hôn nhân.",
      "⚖", "Tranh tụng", "Đại diện tại tòa."
    };
    return c;
  }

  private static Copy realtor() {
    Copy c = base("Trung Realtor", "Môi giới tận tâm khu vực Q.7", "Tìm nhà đúng nhu cầu trong 7 ngày.");
    c.primaryCta = "Nhắn Zalo";
    return c;
  }

  private static Copy course() {
    Copy c = base("SkillSprint", "Khóa học kỹ năng số", "Video + bài tập + mentor.");
    c.plans = new Plan[] {
      new Plan("Self-pace", "699k", "", "Lifetime", "Video\\nQuiz", "Enroll", "#bang-gia", false),
      new Plan("Cohort", "1.9tr", "", "6 tuần", "Mentor\\nPeer group", "Enroll", "#bang-gia", true),
      new Plan("Team", "Liên hệ", "", "Doanh nghiệp", "Invoice\\nLMS", "Sales", "#lien-he", false)
    };
    return c;
  }

  private static Copy wedding() {
    Copy c = base("Ngày Đẹp", "Wedding planner trọn gói", "Concept · vendor · điều phối ngày cưới.");
    c.promo = "Booking 2026 — giữ ngày sớm";
    return c;
  }

  private static Copy conference() {
    Copy c = base("Summit VN 2026", "Hội thảo công nghệ & tăng trưởng", "2 ngày · 40+ speakers.");
    c.primaryCta = "Đăng ký vé";
    c.plans = new Plan[] {
      new Plan("General", "1.2tr", "", "2 ngày", "Keynotes\\nExpo", "Mua vé", "#bang-gia", false),
      new Plan("VIP", "3.5tr", "", "All access", "Workshop\\nDinner", "Mua VIP", "#bang-gia", true),
      new Plan("Startup", "Free*", "", "Apply", "Pitch booth", "Apply", "#lien-he", false)
    };
    return c;
  }

  private static Copy auto() {
    Copy c = base("AutoLine", "Showroom xe đã qua kiểm định", "Bảo hành · trả góp.");
    c.products = new Product[] {
      new Product("Sedan A", "459tr", "2019 · 42.000km", "#"),
      new Product("SUV B", "689tr", "2021 · 28.000km", "#"),
      new Product("Hatch C", "329tr", "2018 · 55.000km", "#")
    };
    return c;
  }

  private static Copy charity() {
    Copy c = base("Quỹ Mở Đường", "Học bổng cho học sinh vùng khó", "Minh bạch · báo cáo quý.");
    c.primaryCta = "Quyên góp";
    c.promo = "Mỗi 100k = 1 suất học phẩm";
    return c;
  }

  private static Copy coach() {
    Copy c = base("Coach Mai", "Coaching sự nghiệp & lãnh đạo", "1:1 · nhóm · workshop.");
    return c;
  }

  private static Copy magazine() {
    Copy c = base("Chiều Magazine", "Tạp chí văn hóa & đời sống", "Thêm bài / mục lục trong Builder.");
    return c;
  }
}
