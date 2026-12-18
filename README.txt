تشغيل الموقع (جافا فقط، من غير أي مكتبات):

من NetBeans:
  1) File > Open Project > اختار فولدر TicketSite
  2) كليك يمين على المشروع > Properties > Run > Main Class = web.WebServer
  3) Run (F6) ثم افتح المتصفح على http://localhost:8080
  (لازم Working Directory تكون فولدر المشروع عشان يلاقي public/index.html، وده الافتراضي في NetBeans)

من الـ Terminal (JDK 8+):
  javac -encoding UTF-8 -d out $(find src -name "*.java")
  java -cp out web.WebServer

الملفات الجديدة: src/web/WebServer.java, src/web/LoggingNotification.java, public/index.html
التعديل الوحيد على كودك: إضافة setRefundPolicy و setNotificationChannel في BookingService.
Main.java القديم لسه شغال زي ما هو (الاختبارات بتاعتك).
