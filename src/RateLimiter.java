import java.util.Deque;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.Map;

public class RateLimiter {
    private static final long TEN_SECONDS=10*1000;
    private static final long MAX_REQUESTS_PER_MINUTE = 10;

    private final Map<String, Deque<Long>> userRequestsMap;

    public RateLimiter() {
        this.userRequestsMap = new HashMap<>();
    }

    private synchronized boolean isAllowed(String userId){
        long currentTimestamp=System.currentTimeMillis();

        // If the userId is present : it will return the respective value for that userId as a Key
        // else it will create a new Deque
        Deque<Long> requestTimestamps = userRequestsMap.computeIfAbsent(userId, i->new LinkedList<>());

        //Cleanup of Old Requests
        cleanUpOldRequests(requestTimestamps,currentTimestamp);

        //if the User has fewer requests than maximum allowed requests -> allow the Requests
        if(requestTimestamps.size() < MAX_REQUESTS_PER_MINUTE){
            requestTimestamps.add(currentTimestamp);
            return true;
        }else{
            return false;
        }
    }

    private void cleanUpOldRequests(Deque<Long>requestsTimeStamp,long currentTimeStamp){
        //Remove Requests older than 10 seconds
        while(!requestsTimeStamp.isEmpty() && currentTimeStamp-requestsTimeStamp.peek() > TEN_SECONDS){
            requestsTimeStamp.poll();
        }
    }
    public static void main(String[] args) throws InterruptedException {
        RateLimiter rateLimiter=new RateLimiter();
        String user="User-1";

        for(int i=0;i<105;i++){
            boolean allowed=rateLimiter.isAllowed(user);
            System.out.println("Request "+ (i+1) +" for user1 :" + (allowed ? " allowed" : "  denied"));
            try{
                Thread.sleep(500);
            }catch (InterruptedException e){
                Thread.currentThread().interrupt();
            }
        }
    }
}

/*
Deque vs Queue
 */