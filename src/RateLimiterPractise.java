import java.util.*;
import java.util.random.RandomGenerator;

public class RateLimiterPractise {
    private static final long TEN_SECONDS = 3*1000;
    private static final long ALLOWED_REQUESTS = 5;

    private final Map<String, Deque<Long>> hm;

    public RateLimiterPractise(){
        hm= new HashMap<>();
    }


    private synchronized boolean isAllowed(String userId){
        long currentTimeStamp = System.currentTimeMillis();
        Deque<Long>userRequestTimeStamp = hm.computeIfAbsent(userId, i-> new LinkedList<>());

        cleanUpOldRequests(userRequestTimeStamp,currentTimeStamp);

        if(userRequestTimeStamp.size() < ALLOWED_REQUESTS){
            userRequestTimeStamp.add(currentTimeStamp);
            return true;
        }else{
            return false;
        }
    }


    private void cleanUpOldRequests(Deque<Long>userRequestTimeStamp, long currentTimeStamp){
        while( !userRequestTimeStamp.isEmpty() && currentTimeStamp - userRequestTimeStamp.peek() > TEN_SECONDS) {
            userRequestTimeStamp.poll();
        }
    }

    public static void main(String[] args) {
            RateLimiterPractise rateLimiterPractise = new RateLimiterPractise();
            String user = "user-1";

            for(int i=0;i<50;i++){
                try {
                    Thread.sleep(RandomGenerator.getDefault().nextInt(200,300));
                    System.out.println("Request No : " + (i + 1) + " is allowed for user :" + user + " : " + rateLimiterPractise.isAllowed(user));
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }
            }
    }
}
