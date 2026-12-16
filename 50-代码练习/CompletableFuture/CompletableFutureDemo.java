import java.util.concurrent.CompletableFuture;
public class CompletableFutureDemo {
    static void sleep(long ms){
        try{
            Thread.sleep(ms);
        } catch (InterruptedException e) {

        }
    }
    public static void main(String[] args) throws Exception {
        long start = System.currentTimeMillis();
        // CompletableFuture
        CompletableFuture<String> coursefuture = CompletableFuture.supplyAsync(() -> {
            sleep(1000);
            return "瑜伽入门";
        });
        // thenApply
        CompletableFuture<Integer> lengthfuture = coursefuture.thenApply(String::length);
        // 第二个异步任务
        CompletableFuture<Integer> bookedfuture = CompletableFuture.supplyAsync(() -> {
            sleep(800);
            return 15;
        });
        CompletableFuture<String> result = coursefuture
                .thenCombine(bookedfuture, (course, booked) -> {
                    return course + "，报名人数：" + booked;
                });
        System.out.println("课程名长度："+lengthfuture.get());
        System.out.println("课程信息：" + result.get());
        System.out.println("耗时：" + (System.currentTimeMillis() - start)+"ms");
    }
}
