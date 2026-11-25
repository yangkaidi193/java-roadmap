public class VolatileDemo {
    private static  volatile  boolean flag = false;

    public static void main(String[] args) throws Exception {
        new Thread(() -> {
            while (!flag) { }          // 空转等flag变true
            System.out.println("子线程看到了flag");
        }).start();

        Thread.sleep(1000);
        flag = true;                    // 主线程改flag
        System.out.println("主线程已改flag=true");
    }
}