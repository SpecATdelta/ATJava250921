import com.codeborne.selenide.Configuration;
import com.codeborne.selenide.ElementsCollection;
import com.codeborne.selenide.SelenideElement;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

import static com.codeborne.selenide.Selenide.$$;
import static com.codeborne.selenide.Selenide.open;

class Linkz implements Callable<Integer> {
    private final int timeout = 4000;
    private final String taskHref;

    public Linkz(String taskHref) {
        this.taskHref = taskHref;
    }

    @Override
    public Integer call() throws Exception {
        HttpURLConnection connection = null;
        int responseCode = 403;
        try {
            URL urlObj = new URL(taskHref);
            connection = (HttpURLConnection) urlObj.openConnection();
            connection.setRequestMethod("HEAD");
            connection.setConnectTimeout(timeout);
            connection.setReadTimeout(timeout);
            connection.setInstanceFollowRedirects(false);

            responseCode = connection.getResponseCode();
        } catch (RuntimeException e) {
            System.out.println(taskHref + "-----------------------------------");
        }
        finally {
            if (connection != null) {
                connection.disconnect();
            }
        }

        return responseCode;
    }
}

class LinkzTest {
    private static final AtomicInteger taskCounter = new AtomicInteger(0);
    private static ElementsCollection allLinks;
    private static Set<String> hrefS = new HashSet<>();

    @BeforeAll
    static void beforeAll() {
        Configuration.browser = "firefox";
        Configuration.timeout = 8_000;
        Configuration.headless = true;
        open("https://slqa.ru/");
        allLinks = $$("a[href]");
    }

    @Test
    void threadHrefTest() {
        for (SelenideElement linkElement : allLinks) {
            String href = linkElement.getAttribute("href");
            if (href != null && !href.isEmpty() && !href.startsWith("#") && !href.startsWith("javascript:")) {
                hrefS.add(href); //убираем дубликаты
            }
        }
        ArrayList<String> hrefSet = new ArrayList<>(hrefS);
        int allLinksSize = hrefSet.size();
        System.out.println("Ссылок на странице - " + allLinks.size() + ", из них целевых - " + allLinksSize);
        String href = "";
        ArrayList<String> brokenLinks = new ArrayList<>();

        int cpu = Runtime.getRuntime().availableProcessors(); //допустимое количество потоков
        System.out.println("допустимое количество потоков - " + cpu);
        long startTime = System.nanoTime();

        ExecutorService executor = Executors.newFixedThreadPool(cpu);
        CompletionService<Integer> completionService = new ExecutorCompletionService<>(executor);

        if (allLinksSize <= cpu) cpu = allLinksSize; //меньше чем одно заполнение пула
        for (int i = 0; i < cpu; i++) {
            int taskId = taskCounter.incrementAndGet();
            href = hrefSet.get(taskId - 1);
            completionService.submit(new Linkz(href)); //заполняем начальный пул потоков
        }

        int hrefTask = 0;
        while (hrefTask < allLinksSize) {
            try {
                Future<Integer> complFuture = completionService.take();
                int responseCode = complFuture.get(); //ждём окончания работы потока и получаем код возврата
                hrefTask++;
                if (responseCode >= 400) {
                    brokenLinks.add(href + responseCode);
                    System.out.println("Битая ссылка: " + href + " - HTTP " + responseCode);
                } else {
                    System.out.println(responseCode + " Ok " + href);
                }

                if (taskCounter.get() < allLinksSize) {
                    int newTaskId = taskCounter.incrementAndGet();
                    href = hrefSet.get(newTaskId - 1);
                    completionService.submit(new Linkz(href)); //запускаем новый поток
                    System.out.println(href + " task " + newTaskId);
                }

            } catch (InterruptedException | ExecutionException e) {
                e.printStackTrace();
            }
        }
        executor.shutdown();
        System.out.println("Время выполнения " + Math.round((System.nanoTime() - startTime) / 1e9) + " сек"); //время выполнения
        System.out.println(brokenLinks);
        assert brokenLinks.isEmpty();
    }
}

