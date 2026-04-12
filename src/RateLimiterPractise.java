import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.Queue;

public class RateLimiterPractise {
    Queue<Request> q;
    static final int allowed_request=10;
    static final int window_size=10*1000;

    public RateLimiterPractise(){
        q=new LinkedList<>();
    }

    public synchronized boolean isAllowed(Integer userId){
        Long requestTs=System.currentTimeMillis();
        cleanUpOldRequest(requestTs);
        if(q.size() < allowed_request){
            q.add(createRequest(userId,requestTs));
            return true;
        }else {
            return false;
        }

    }

    public void cleanUpOldRequest(Long requestTs){
        while(!q.isEmpty() && System.currentTimeMillis()-q.peek().timeStamp > window_size){
            q.poll();
        }
    }

    public Request createRequest(Integer userId,Long requestTs){
        return new Request(userId,requestTs);
    }

    public static void main(String[] args) {
        RateLimiterPractise rateLimiterPractise=new RateLimiterPractise();
        Integer userId=1;
            for(int i=0;i<100;i++){
                boolean status = rateLimiterPractise.isAllowed(userId);
                System.out.println("Request Number:"+i+" user-1:"+ (status ? "Allowed":"Denied") +":" + LocalDateTime.now());
                try{
                    Thread.sleep(500);
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }
            }
    }
}
