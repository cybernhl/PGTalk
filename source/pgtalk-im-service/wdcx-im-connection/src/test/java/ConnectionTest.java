import com.corundumstudio.socketio.Transport;
import com.google.common.util.concurrent.ThreadFactoryBuilder;
import io.socket.client.IO;
import io.socket.client.Socket;
import lombok.extern.slf4j.Slf4j;
import okhttp3.*;

import java.net.URISyntaxException;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.SynchronousQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

/**
 * 连接测试
 *
 * @author Tyd
 * @date 2020/08/04 19:08
 */
@Slf4j
public class ConnectionTest {

    private static Dispatcher dispatcher = new Dispatcher(
            new ThreadPoolExecutor(0, Integer.MAX_VALUE, 60L, TimeUnit.SECONDS, new SynchronousQueue<Runnable>(),
                    new ThreadFactoryBuilder().setNameFormat("dispatcher-%d").build()));

    private static OkHttpClient client = new OkHttpClient.Builder()
            .connectionPool(new ConnectionPool(8, 5, TimeUnit.MINUTES)).dispatcher(dispatcher).build();


    private static WebSocket.Factory wsFactory = client;
    private static Call.Factory callFactory = client;

    static {
        dispatcher.setMaxRequests(10000);
        dispatcher.setMaxRequestsPerHost(10000);
        IO.setDefaultOkHttpWebSocketFactory(wsFactory);
        IO.setDefaultOkHttpCallFactory(callFactory);
    }

    private static AtomicLong totalTime = new AtomicLong(0);


    public static void main(String[] args) throws InterruptedException {

        int beginIndex = 1;
        int totalCount = 1;
        try {
            ThreadPoolExecutor threadPoolExecutor = new ThreadPoolExecutor(
                    1000, 1000 + 1000, 100, TimeUnit.SECONDS, new LinkedBlockingQueue<>(10000000));
            AtomicLong time = new AtomicLong(System.currentTimeMillis());
            AtomicInteger atomicInteger = new AtomicInteger(0);

            Map<Long, Socket> map = new HashMap<>();
            for (int i = 0; i < 5000; i++) {
                IO.Options options = new IO.Options();
                options.transports = new String[]{Transport.POLLING.getValue()};
                options.reconnectionAttempts = 0;
                options.callFactory = callFactory;
                options.webSocketFactory = wsFactory;
                options.reconnectionDelay = 100;//失败重连的时间间隔
                options.timeout = 1000000;//连接超时时间(ms)
                String url = "http://192.168.2.55:9092";
                Socket socket = IO.socket(url + "?device=1&token=" + "", options);
                socket.connect();
            }
        } catch (URISyntaxException e) {
            e.printStackTrace();
        }
    }

}
