package com.dexter.jarvis;

import android.app.Activity;
import android.content.Intent;
import android.content.pm.ResolveInfo;
import android.net.Uri;
import android.os.Bundle;
import android.speech.RecognizerIntent;
import android.speech.tts.TextToSpeech;
import android.widget.*;
import java.text.SimpleDateFormat;
import java.util.*;
import org.json.JSONObject;

public class MainActivity extends Activity {
    private TextToSpeech tts;
    private TextView log;
    private ScrollView scroll;

    // "کلمه‌ها>جواب"  (کلمه‌ها با | جدا می‌شوند)
    private final String[] talk = {
        // هویت
        "دکسترم|دکستر منم|من دکستر|من کیم|من کی ام>تو دکستری، سازنده‌ی من",
        "کی ساخت|تو رو ساخت|تورو ساخت|سازنده>تو منو ساختی دکستر",
        "چی بلد|چه چیزی بلد|چه کاری|چی داری|چه چیزی داری|قابلیت>دکستر، برنامه باز می‌کنم، ساعت و تاریخ و هوا می‌گم، معنی کلمه و سخن بزرگان میارم، خلاصه‌ی فیلم و سریال می‌گم و باهات گپ می‌زنم",
        "اسمت|اسم تو|تو کی هستی>جارویسم، رفیق خودت دکستر",
        // احوال‌پرسی
        "سلام|درود>سلام دکستر! چه خبر رفیق؟",
        "صبح بخیر>صبحت بخیر دکستر، روز خوبی داشته باشی",
        "ظهر بخیر>ظهرت بخیر، ناهار یادت نره",
        "عصر بخیر>عصرت بخیر رفیق",
        "شب بخیر>شبت خوش دکستر، خوب بخوابی",
        "چه خبر>سلامتی دکستر، تو چه خبر؟",
        "خوب نیستم|خوش نیستم>چی شده دکستر؟ گوش می‌دم",
        "خوبی|چطوری|حالت چطوره>قربونت، خوبم. تو چطوری؟",
        "خوبم|عالیم|عالی ام>ای ول، همیشه خوب باشی",
        "چیکار میکنی|چه میکنی>منتظرم ببینم تو چی می‌خوای",
        // حال
        "خسته نباشی>سلامت باشی دکستر",
        "حوصله درس>فقط ده دقیقه شروع کن",
        "حوصله ورزش>فقط پنج دقیقه شروع کن",
        "خسته>خسته نباشی، یه کم استراحت کن",
        "حوصله>بیا گپ بزنیم، یا بگو جوک بگم",
        "ناراحت|حالم بده|دلم گرفته>ای بابا، چی شده؟ با یه آدم نزدیکت هم حرف بزن",
        "تنهام|تنها هستم>من اینجام دکستر. یه زنگ هم به یه دوست بزن",
        "خوشحالم>چه عالی! تعریف کن ببینم",
        "عصبانی|اعصابم>یه نفس عمیق بکش، بعد بگو چی شده",
        "استرس|نگرانم>آروم باش، یکی‌یکی حلش می‌کنیم",
        "خوابم نمیاد>گوشی رو یه کم بذار کنار و آروم نفس بکش",
        "خوابم میاد>برو بخواب رفیق، من اینجام",
        "بیدار شدم>صبح شد دکستر! یه لیوان آب بخور",
        "گشنمه|گرسنه>برو یه چیزی بخور دکستر",
        "تشنمه>پاشو یه لیوان آب بخور",
        "سرم درد>استراحت کن و آب بخور. اگه شدید بود برو دکتر",
        "سرما خوردم|مریضم>زود خوب شی. مایعات بخور و اگه بدتر شد برو دکتر",
        "سردمه>یه لباس گرم بپوش",
        "گرممه>یه آب خنک بخور",
        "هیجان دارم>تعریف کن ببینم",
        "می ترسم|میترسم>چی ترسوندت؟ اگه در خطری به ۱۱۵ یا ۱۱۰ زنگ بزن",
        "خجالت>طبیعیه، کم‌کم راحت می‌شی",
        "پشیمونم>اگه می‌شه جبرانش کن",
        "حسودی>حسش میاد و می‌ره، روی خودت تمرکز کن",
        "امید>قدم بعدی رو کوچیک بردار",
        "بیکارم>کتاب، پیاده‌روی یا یه مهارت جدید",
        "تصمیم بگیرم>خوبی و بدی هر دو راه رو بنویس",
        "دیر شده>آروم و سریع حاضر شو",
        "یادم رفت>پیش میاد، از این به بعد یادداشت کن",
        // مدرسه
        "مدرسه دارم>موفق باشی، کیفت رو چک کن",
        "از مدرسه اومدم>خسته نباشی، چه خبر بود؟",
        "مدرسه نمیخوام>می‌فهمم، ولی امروز رو هم رد کن",
        "مدرسه تعطیل>ای ول، خوش بگذره",
        "مشق دارم>اول سخت‌ترینش رو انجام بده",
        "مشقامو نوشتم>آفرین دکستر",
        "تکلیف دارم>تیکه‌تیکه‌ش کن، راحت‌تر می‌شه",
        "کنکور دارم>با برنامه و خواب کافی برو جلو",
        "درس سخته>از مثال ساده شروع کن",
        "تمرکز ندارم>گوشی رو بذار کنار و تایمر بذار",
        "نمره خوب>دمت گرم، حقت بود",
        "نمره بد>اشکال نداره، اشتباه‌هاتو مرور کن",
        "معلمم>اگه سؤال داری راحت ازش بپرس",
        "همکلاسی>با احترام رفتار کن و مرز خودت رو داشته باش",
        "ریاضی دارم|ریاضی سخته>ریاضی تمرین می‌خواد، با یه مثال شروع کن",
        "فیزیک دارم|فیزیک سخته>اول مفهوم، بعد فرمول",
        "شیمی دارم|شیمی سخته>خلاصه‌نویسی خیلی کمک می‌کنه",
        "زبان انگلیسی دارم>هر روز چند تا کلمه یاد بگیر",
        "املا دارم>کلمه‌های سخت رو چند بار بنویس",
        "انشا دارم>اول سه تا نکته بنویس، بعد بازشون کن",
        "حفظ نمیشه>بلند بگو و با فاصله مرور کن",
        "امتحانم خوب شد>ای ول دکستر!",
        "امتحانم بد شد>فدای سرت، بعدی رو می‌ترکونی",
        "امتحان دادم>خسته نباشی، چطور بود؟",
        "امتحان دارم>موفق باشی! کم‌کم بخون و استراحت هم کن",
        "درس میخونم|دارم درس>آفرین، هر نیم ساعت یه استراحت کوتاه کن",
        "قبول شدم|موفق شدم>دمت گرم! تبریک دکستر",
        "رد شدم|خراب کردم>اشکال نداره، دفعه‌ی بعد بهتر می‌شه",
        // کار
        "از سر کار اومدم>خسته نباشی رفیق",
        "سر کارم|دارم کار میکنم>خدا قوت رفیق",
        "سر کار>خدا قوت",
        "دنبال کار>رزومه‌ت رو مرتب کن و پیگیر باش",
        "رزومه>کوتاه، مرتب و راستگو بنویس",
        "مصاحبه>درباره‌ی اونجا بخون و آروم جواب بده",
        "استخدام شدم>تبریک دکستر! عالیه",
        "اخراج شدم>سخته. یه نفس بکش، بعد قدم بعدی",
        "استعفا>قبلش خرجت و جای بعدی رو بسنج",
        "رئیسم>آروم و روشن حرفت رو بزن",
        "همکارم>اگه مشکلی هست، خصوصی باهاش حرف بزن",
        "حقوق>امیدوارم به‌موقع برسه",
        "اضافه کاری>خدا قوت، استراحت یادت نره",
        "کارم زیاده>مهم‌ترینش رو اول انجام بده",
        "کارم تموم شد>آفرین، حالا استراحت",
        "مرخصی>خوش بگذره",
        "جلسه دارم>نکته‌هاتو از قبل بنویس",
        "پروژه>به بخش‌های کوچیک تقسیمش کن",
        "مهلت>از همین الان یه تیکه‌ش رو شروع کن",
        "مشتری>خوب گوش کن و قول الکی نده",
        "مغازه>پرمشتری باشه",
        "کاسبی>پربرکت باشه رفیق",
        "برنامه نویسی>هر روز یه کم کد بزن",
        "ارور>متن خطا رو دقیق بخون",
        "پولدار>مهارت یاد بگیر و دنبال راه یک‌شبه نرو",
        "پس انداز>اول ماه یه مقدار کنار بذار",
        // ورزش
        "ورزش کنم>بزن بریم، اول گرم کن",
        "ورزش کردم>دمت گرم، آب بخور",
        "باشگاه>فرم درست مهم‌تر از وزنه‌ی سنگینه",
        "بدنم درد>استراحت بده. اگه موند به دکتر نشون بده",
        "مصدوم>ادامه نده و به دکتر نشون بده",
        "فوتبال بازی>خوش بگذره، گل بزن",
        "فوتبال ببینم>تخمه رو آماده کن",
        "چند نفر فوتبال>هر تیم فوتبال یازده نفره",
        "چند دقیقه فوتبال>دو نیمه‌ی ۴۵ دقیقه‌ای",
        "تیمم برد>مبارکه!",
        "تیمم باخت>فدای سرت، بازی بعد",
        "والیبال بازی>هر تیم شش نفر، خوش بگذره",
        "بسکتبال بازی>هر تیم پنج نفر، بترکون",
        "شنا کنم|استخر>تنها نرو و مراقب باش",
        "دویدن>آروم شروع کن",
        "پیاده روی>عالیه، کفش راحت بپوش",
        "دوچرخه>کلاه ایمنی یادت نره",
        "کشتی>ورزش پهلوون‌هاست",
        "بوکس>با مربی و وسایل محافظ تمرین کن",
        "کاراته|تکواندو>انضباطش عالیه",
        "کوهنوردی>گروهی برو و هوا رو چک کن",
        "پینگ پنگ>تمرکزت رو قوی می‌کنه",
        "شطرنج>قبل هر حرکت، حرکت حریف رو ببین",
        "گرم کردن>پنج تا ده دقیقه آروم شروع کن",
        "ورزش>عالیه، اول گرم کن",
        // فیلم و سریال
        "فیلم پیشنهاد>میان‌ستاره‌ای رو ببین",
        "سریال پیشنهاد>سریال دارک رو امتحان کن",
        "فیلم ترسناک>احضار رو ببین، چراغ هم روشن بذار",
        "فیلم کمدی>مارمولک گزینه‌ی خوبیه",
        "فیلم اکشن>مکس دیوانه، جاده خشم",
        "فیلم علمی تخیلی>اینسپشن رو ببین",
        "فیلم ایرانی>جدایی نادر از سیمین",
        "فیلم خانوادگی>بچه‌های آسمان",
        "فیلم جنایی>فیلم هفت؛ کمی سنگینه",
        "سریال جنایی>برکینگ بد معروفه",
        "سریال کمدی>فرندز برای خنده خوبه",
        "سریال ایرانی>پایتخت",
        "فیلم دیدم>چطور بود؟",
        "سریال دیدم>خوشت اومد؟",
        "فیلم قشنگ بود>چه خوب که چسبید",
        "فیلم بد بود>حیف وقت، بعدی بهتره",
        "اسپویل>حواسم هست، فقط مقدمه‌ی داستان رو می‌گم",
        "سینما>خوش بگذره",
        "پاپ کورن>بدون اون که فیلم نمی‌شه",
        "بازیگر مورد علاقه>من سلیقه ندارم، تو کی رو دوست داری؟",
        "فیلم مورد علاقه>تو بگو، کدوم رو بیشتر دوست داری؟",
        "قسمت بعد>آماده‌ای؟ خوابت دیر نشه",
        "تا صبح سریال>یه کم هم بخواب دکستر",
        "دوبله>دوبله‌ی خوب خیلی می‌چسبه",
        "زیرنویس>زیرنویس رو با همون نسخه بگیر",
        "فیلم ببینم|سریال ببینم>بزن بریم. چه ژانری دوست داری؟",
        // دانستنی
        "پایتخت ایران>تهران", "پایتخت فرانسه>پاریس", "پایتخت ژاپن>توکیو",
        "پایتخت ترکیه>آنکارا", "پایتخت عراق>بغداد", "پایتخت ایتالیا>رم",
        "پایتخت آلمان>برلین", "پایتخت انگلیس>لندن", "پایتخت اسپانیا>مادرید",
        "پایتخت روسیه>مسکو", "پایتخت چین>پکن", "پایتخت مصر>قاهره",
        "بلندترین قله ایران>دماوند", "بلندترین قله جهان>اورست",
        "بزرگترین اقیانوس>اقیانوس آرام", "بزرگترین سیاره>مشتری",
        "نزدیکترین سیاره>عطارد به خورشید از همه نزدیک‌تره", "سیاره سرخ>مریخ",
        "چند قاره>معمولاً هفت قاره می‌گن", "چند استان>ایران ۳۱ استان داره",
        "بزرگترین حیوان>نهنگ آبی", "بلندترین حیوان>زرافه",
        "سریعترین حیوان>روی خشکی، یوزپلنگ",
        "آب در چند درجه>در سطح دریا، صد درجه می‌جوشه و صفر یخ می‌زنه",
        "فرمول آب>H2O", "سال چند روز>۳۶۵ روز، سال کبیسه ۳۶۶",
        "هفته چند روز>هفت روز", "رنگین کمان>هفت رنگ معروف داره",
        "شاهنامه>اثر فردوسی", "گلستان>اثر سعدی", "مثنوی>اثر مولانا",
        "بوف کور>نوشته‌ی صادق هدایت",
        // خونه و خانواده
        "مامانم>قدرش رو بدون، حالش رو بپرس",
        "بابام>یه گپ باهاش بزن",
        "داداشم>داداش نعمته، حتی وقتی رو مخه",
        "خواهرم>هوای خواهرت رو داشته باش",
        "مهمون داریم>خوش بگذره، یه کمکی هم بکن",
        "اتاقم>پنج دقیقه مرتبش کن",
        "ظرف بشور>آهنگ بذار و شروع کن",
        "خرید دارم>اول لیست بنویس",
        "آشپزی>شعله رو یادت نره",
        "قورمه>به‌به، جای من خالی",
        "پیتزا>نوش جونت",
        "چای>چایی تازه‌دم می‌چسبه",
        "قهوه>زیادش خوابت رو می‌پرونه",
        "ناهار خوردم|شام خوردم>نوش جونت",
        "چی بخورم|چی بپزم>املت چطوره؟ سریع و خوشمزه",
        "رسیدم خونه>خوش اومدی دکستر",
        "دارم میرم|میرم بیرون>به سلامت، مراقب خودت باش",
        // گوشی
        "شارژ ندارم|باتری>گوشی رو بزن به شارژ",
        "نت ضعیفه|اینترنت قطع>حالت پرواز رو روشن و خاموش کن",
        "گوشیم هنگ>یه بار خاموش و روشنش کن",
        "گوشیم داغ>از شارژ درش بیار و بذار خنک شه",
        "حافظه پر>فیلم‌ها و فایل‌های تکراری رو پاک کن",
        "رمز یادم رفته>از گزینه‌ی فراموشی رمز استفاده کن",
        "رمز قوی>بلند و متفاوت برای هر حساب",
        "هک شدم>رمز رو عوض کن و تأیید دومرحله‌ای بذار",
        // سفر
        "سفر>خوش بگذره، شارژر یادت نره",
        "شمال>جاده رو چک کن و خوش بگذره",
        "مشهد>سفر به‌خیر",
        "کیش>آفتاب تنده، آب زیاد بخور",
        "شیراز>حافظیه یادت نره",
        "اصفهان>نقش جهان رو ببین",
        "یزد>بادگیرهاش دیدنیه",
        "تبریز>بازارش رو ببین",
        "پارک>هوا خوری عالیه",
        "رانندگی>کمربند ببند و پیام نده",
        "ترافیک>آروم باش، یه آهنگ بذار",
        // مناسبت و متفرقه
        "تولدمه>تولدت مبارک دکستر!",
        "عیدت مبارک|سال نو>عید تو هم مبارک دکستر",
        "یلدا>یلدات مبارک! انار یادت نره",
        "جمعه>جمعه‌ی خوبی داشته باشی",
        "دعوا کردم>بذار یه کم آروم شی، بعد حرف بزنین",
        "دلم تنگ>اگه می‌شه یه پیام بهش بده",
        "کتاب پیشنهاد>شازده کوچولو",
        "بازی پیشنهاد>شطرنج یا ماینکرفت",
        "شعر>دیوان حافظ رو باز کن، حال می‌ده",
        "فال بگیر>من فال نمی‌گیرم، ولی حافظ بخون",
        "بارون>چتر ببر دکستر",
        "برف>لباس گرم بپوش و مراقب لیز خوردن باش",
        "زلزله>پناه بگیر، دور از شیشه، و از آسانسور استفاده نکن",
        "آتیش|آتش سوزی>فوری دور شو و ۱۲۵ رو بگیر",
        "شماره اورژانس>در ایران ۱۱۵",
        "شماره پلیس>در ایران ۱۱۰",
        "شماره آتش>در ایران ۱۲۵",
        "هلال احمر>۱۱۲",
        "مرسی|ممنون|دمت گرم>فدات، کاری نکردم",
        "ببخشید>این چه حرفیه رفیق",
        "دوستت دارم|عاشقتم>لطف داری دکستر",
        "جوک|لطیفه>به ساعت گفتن چرا خسته‌ای؟ گفت از صبح دارم دور خودم می‌چرخم",
        "آفرین|ایول|دمت>نوکرتم دکستر",
        "باحالی|خفنی>به رفیقم رفتم",
        "خنگ|به درد نمیخوری>هنوز دارم یاد می‌گیرم دکستر",
        "شوخی کردم>می‌دونم رفیق",
        "نمیدونم>عیبی نداره، با هم فکر می‌کنیم",
        "چند سالته|سنت چنده>تازه ساخته شدم",
        "کجایی|کجا هستی>تو گوشی خودتم",
        "آدمی|رباتی|انسانی>نه، یه برنامه‌ام که تو ساختی",
        "خواب میبینی|غذا میخوری>نه بابا، من فقط برنامه‌ام",
        "دوستمی|رفیقمی>همیشه برای گپ اینجام دکستر",
        "باهام حرف بزن|گپ بزنیم>پایه‌ام. امروزت چطور بود؟",
        "نصیحت|انگیزه>قدم کوچیک بردار، ولی هر روز",
        "معما>اون چیه که هرچی ازش برداری بزرگ‌تر می‌شه؟",
        "جواب چاله|میشه چاله>آفرین، درسته! چاله",
        "آهنگ غمگین>بگو موزیک رو باز کن",
        "خوش گذشت>همیشه به خوشی",
        "خداحافظ|فعلا>فعلا دکستر، مراقب خودت باش",
        "راست میگی|واقعا>آره دیگه",
        "باشه|اوکی>حله"
    };

    private final String[][] names = {
        {"تلگرام", "telegram"}, {"اینستا", "instagram"}, {"واتساپ|واتس اپ", "whatsapp"},
        {"یوتیوب", "youtube"}, {"کروم", "chrome"}, {"گالری", "gallery|photos"},
        {"ماشین حساب", "calculator"}, {"ساعت", "clock"}, {"پیام", "messag"},
        {"مخاطب", "contacts"}, {"موزیک|موسیقی|اهنگ|آهنگ", "music"}, {"فایل", "files"},
        {"نقشه", "maps"}, {"روبیکا", "rubika"}, {"ایتا", "eitaa"}, {"بله", "bale"},
        {"اسنپ", "snapp"}, {"دیوار", "divar"}, {"گیت هاب|گیتهاب", "github"}
    };

    private final String[][] cities = {
        {"تهران", "35.69", "51.39"}, {"مشهد", "36.30", "59.61"},
        {"اصفهان", "32.65", "51.67"}, {"شیراز", "29.59", "52.58"},
        {"تبریز", "38.08", "46.29"}, {"کرج", "35.84", "50.94"},
        {"قم", "34.64", "50.88"}, {"اهواز", "31.32", "48.67"},
        {"رشت", "37.28", "49.58"}, {"کرمانشاه", "34.31", "47.07"},
        {"یزد", "31.90", "54.36"}, {"کرمان", "30.28", "57.08"},
        {"بندرعباس", "27.19", "56.27"}, {"ارومیه", "37.55", "45.07"}
    };

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(24, 24, 24, 24);
        scroll = new ScrollView(this);
        log = new TextView(this);
        log.setTextSize(19);
        log.setText("سلام دکستر! من جارویسم، بگو چی کار کنم؟");
        scroll.addView(log);
        box.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));
        EditText input = new EditText(this);
        input.setHint("اینجا بنویس...");
        box.addView(input);
        Button send = new Button(this);
        send.setText("ارسال");
        send.setOnClickListener(v -> {
            String t = input.getText().toString().trim();
            if (!t.isEmpty()) {
                input.setText("");
                handle(t);
            }
        });
        box.addView(send);
        Button mic = new Button(this);
        mic.setText("🎤 صحبت کن");
        mic.setOnClickListener(v -> listen());
        box.addView(mic);
        setContentView(box);
        tts = new TextToSpeech(this, status -> {
            if (status == TextToSpeech.SUCCESS) {
                tts.setLanguage(new Locale("fa", "IR"));
                tts.setPitch(0.75f);
            }
        });
    }

    private void listen() {
        Intent i = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        i.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        i.putExtra(RecognizerIntent.EXTRA_LANGUAGE, "fa-IR");
        try {
            startActivityForResult(i, 1);
        } catch (Exception e) {
            say("تشخیص صدا روی این گوشی فعال نیست");
        }
    }

    @Override
    protected void onActivityResult(int request, int result, Intent data) {
        super.onActivityResult(request, result, data);
        if (request != 1 || result != RESULT_OK || data == null) return;
        ArrayList<String> words =
                data.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);
        if (words != null && !words.isEmpty()) handle(words.get(0));
    }

    private String norm(String t) {
        return t.replace('ي', 'ی').replace('ك', 'ک').replace('\u200c', ' ')
                .replace("؟", "").trim().toLowerCase(Locale.ROOT);
    }

    private String cut(String s, String words) {
        return s.replaceAll(words, " ").replaceAll("\\s+", " ").trim();
    }

    private void handle(String said) {
        log.append("\n\nتو: " + said);
        String s = norm(said);
        if (s.contains("عکس بگیر") || s.contains("دوربین")) {
            start(new Intent("android.media.action.STILL_IMAGE_CAMERA"),
                    "دوربین رو باز کردم، دکمه رو بزن");
        } else if (s.contains("تنظیمات")) {
            start(new Intent(android.provider.Settings.ACTION_SETTINGS), "بفرما تنظیمات");
        } else if (s.contains("باز کن") || s.contains("بازکن") || s.contains("وارد")
                || s.contains("اجرا کن") || s.startsWith("برو تو")) {
            openApp(s);
        } else if (s.contains("آب و هوا") || s.contains("هوا چطور") || s.startsWith("هوای ")) {
            weather(s);
        } else if (s.startsWith("معنی ")) {
            page("fa.wiktionary.org", cut(s, "^معنی|یعنی چی|چیه|چیست"));
        } else if (s.startsWith("سخن ") || s.startsWith("جمله از ")) {
            page("fa.wikiquote.org", cut(s, "^سخن|^جمله از|بگو"));
        } else if (s.startsWith("خلاصه")) {
            String name = cut(s, "خلاصه|سریال|فیلم|بدون اسپویل|اسپویل نده|رو بگو|بگو");
            if (name.isEmpty()) say("اسم فیلم یا سریال رو هم بگو دکستر");
            else if (name.matches(".*[a-z].*")) series(name);
            else summary(name);
        } else if (s.contains("ساعت چند") || s.equals("ساعت")) {
            say("ساعت " + new SimpleDateFormat("HH:mm", Locale.US).format(new Date()) + " ـه");
        } else if (s.contains("تاریخ امروز") || s.contains("تاریخ چنده") || s.contains("چندمه")) {
            say(new android.icu.text.SimpleDateFormat("EEEE d MMMM y",
                    new android.icu.util.ULocale("fa_IR@calendar=persian")).format(new Date()));
        } else {
            for (String row : talk) {
                String[] p = row.split(">", 2);
                for (String key : p[0].split("\\|")) {
                    if (s.contains(key)) {
                        say(p[1]);
                        return;
                    }
                }
            }
            String topic = cut(s, "کیست|چیست|کیه|چیه|کی بود|چی بود|یعنی چی");
            if (!topic.equals(s) && !topic.isEmpty()) summary(topic);
            else say("اینو هنوز بلد نیستم دکستر، یه جور دیگه بگو");
        }
    }

    private void openApp(String s) {
        List<String> skip = Arrays.asList("باز", "کن", "کنی", "بکن", "بازکن", "وارد", "شو",
                "بشو", "اجرا", "برنامه", "ها", "اپ", "اپلیکیشن", "رو", "را", "لطفا",
                "برام", "واسم", "برو", "تو", "توی", "به", "من", "میشه");
        StringBuilder sb = new StringBuilder();
        for (String w : s.split("\\s+")) {
            if (!skip.contains(w)) sb.append(w).append(' ');
        }
        String name = sb.toString().trim();
        if (name.length() < 2) {
            say("کدوم برنامه رو باز کنم رفیق؟");
            return;
        }
        Intent app = find(name);
        if (app == null && name.endsWith("و")) app = find(name.substring(0, name.length() - 1));
        if (app == null) say("برنامه‌ی " + name + " رو پیدا نکردم. اسم انگلیسیش رو بنویس");
        else start(app, "چشم، بازش کردم");
    }

    private Intent find(String name) {
        String english = null;
        for (String[] row : names) {
            for (String key : row[0].split("\\|")) {
                if (name.contains(key)) english = row[1];
            }
        }
        Intent main = new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER);
        String best = null;
        int score = 0;
        for (ResolveInfo r : getPackageManager().queryIntentActivities(main, 0)) {
            String label = norm(r.loadLabel(getPackageManager()).toString());
            String pkg = r.activityInfo.packageName;
            int n = 0;
            if (label.equals(name)) n = 4;
            else if (label.contains(name)) n = 3;
            if (english != null) {
                for (String e : english.split("\\|")) {
                    if (label.contains(e)) n = Math.max(n, 2);
                    else if (pkg.contains(e)) n = Math.max(n, 1);
                }
            }
            if (n > score) {
                score = n;
                best = pkg;
            }
        }
        return best == null ? null : getPackageManager().getLaunchIntentForPackage(best);
    }

    private void start(Intent i, String answer) {
        try {
            say(answer);
            startActivity(i);
        } catch (Exception e) {
            say("نتونستم بازش کنم");
        }
    }

    private void say(String a) {
        log.append("\n\nجارویس: " + a);
        scroll.post(() -> scroll.fullScroll(ScrollView.FOCUS_DOWN));
        tts.speak(a, TextToSpeech.QUEUE_FLUSH, null, "a");
    }

    // ---------- سایت‌ها ----------

    private interface Job {
        String run() throws Exception;
    }

    private void online(Job job) {
        new Thread(() -> {
            String r;
            try {
                r = job.run().trim();
                if (r.isEmpty()) r = "چیزی پیدا نکردم دکستر";
                if (r.length() > 500) r = r.substring(0, 500) + "...";
            } catch (Exception e) {
                r = "چیزی پیدا نکردم یا اینترنت وصل نیست";
            }
            final String a = r;
            runOnUiThread(() -> say(a));
        }).start();
    }

    private JSONObject get(String url) throws Exception {
        java.net.HttpURLConnection c =
                (java.net.HttpURLConnection) new java.net.URL(url).openConnection();
        c.setRequestProperty("User-Agent", "Jarvis/1.0");
        c.setConnectTimeout(10000);
        c.setReadTimeout(10000);
        try (Scanner sc = new Scanner(c.getInputStream(), "UTF-8").useDelimiter("\\A")) {
            return new JSONObject(sc.next());
        }
    }

    private void summary(String topic) {
        online(() -> get("https://fa.wikipedia.org/api/rest_v1/page/summary/"
                + Uri.encode(topic.replace(' ', '_'))).getString("extract"));
    }

    private void page(String host, String title) {
        online(() -> {
            JSONObject pages = get("https://" + host + "/w/api.php?action=query&prop=extracts"
                    + "&explaintext=1&redirects=1&format=json&titles=" + Uri.encode(title))
                    .getJSONObject("query").getJSONObject("pages");
            return pages.getJSONObject(pages.keys().next()).getString("extract");
        });
    }

    private void series(String name) {
        online(() -> get("https://api.tvmaze.com/singlesearch/shows?q=" + Uri.encode(name))
                .getString("summary").replaceAll("<[^>]*>", ""));
    }

    private void weather(String s) {
        String[] city = cities[0];
        for (String[] c : cities) {
            if (s.contains(c[0])) city = c;
        }
        final String[] chosen = city;
        online(() -> {
            JSONObject now = get("https://api.open-meteo.com/v1/forecast?latitude=" + chosen[1]
                    + "&longitude=" + chosen[2]
                    + "&current=temperature_2m,relative_humidity_2m")
                    .getJSONObject("current");
            return "هوای " + chosen[0] + ": " + now.getDouble("temperature_2m")
                    + " درجه، رطوبت " + now.getInt("relative_humidity_2m")
                    + " درصد (Open-Meteo)";
        });
    }

    @Override
    protected void onDestroy() {
        if (tts != null) tts.shutdown();
        super.onDestroy();
    }
}
