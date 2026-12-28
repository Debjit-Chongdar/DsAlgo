package Thread;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.*;
import java.util.stream.Collectors;

public class Executor_Service {

    public void tenThread(){
        for (int i = 0; i < 10; i++) {
            new Thread(() -> {
                System.out.println(Thread.currentThread().getName());
            }).start();
        }
    }

    // It's not good idea to create 100 threads
    public void hundredThread(){
        int cores = Runtime.getRuntime().availableProcessors();
        System.out.println("cores: "+cores);
        ExecutorService service = Executors.newFixedThreadPool(cores);
        for (int i = 0; i < 100; i++) {
            service.submit(() -> {
                System.out.println(Thread.currentThread().getName());
            });
        }
        service.shutdown();
    }

    public void callableThreads(){
        List<Future<Integer>> futures = new ArrayList<>();
        int cores = Runtime.getRuntime().availableProcessors();
        ExecutorService service = Executors.newFixedThreadPool(cores);
        for (int i = 0; i < 100; i++) {
            Future<Integer> future = service.submit(() -> {
                return new Random().nextInt(9);
            });
            futures.add(future);
        }
        service.shutdown();
        futures.forEach(future -> {
            try {
                System.out.println(future.get());
            } catch (InterruptedException | ExecutionException e) {
                throw new RuntimeException(e);
            }        });
    }

    public void callableThreads(List<Integer> list) throws InterruptedException {
        ExecutorService service = Executors.newFixedThreadPool(10);
        List<Callable<Integer>> callableList = list.stream().map(i ->
            (Callable<Integer>) () -> {return i*5;}
        ).collect(Collectors.toList());

        List<Future<Integer>> futures = service.invokeAll(callableList);
        service.shutdown();

        futures.forEach(future -> {
            try {
                System.out.println(future.get());
            } catch (InterruptedException | ExecutionException e) {
                throw new RuntimeException(e);
            }
        });
    }

    public void chainOfOperations(List<Integer> ids) throws ExecutionException, InterruptedException {
        ExecutorService service = Executors.newFixedThreadPool(10);
        for(int i=0;i<ids.size();i++){
            //fetch employee details from a DB
            Future<String> empFuture = service.submit(new RandomCallable("Empl:"+i));
            //fetch tax rate of the employee
            Future<String> rateFuture =  service.submit(new RandomCallable(empFuture.get()));
            //calculate tax
            String tax = empFuture.get() + rateFuture.get();
            //send email
            service.submit(()-> System.out.println("Send email"+tax));
        }
        // OR
        List<CompletableFuture<Void>> futures = ids.stream().map(id -> {
            return CompletableFuture.supplyAsync(()-> fetchEmp(id))
                    .thenApplyAsync(emp -> fetchTaxRate(emp))
                    .thenApplyAsync(tax -> calculate(tax))
                    .thenAcceptAsync(taxvalue -> sendEmail(taxvalue));
        }).toList();

        service.shutdown();

        CompletableFuture.allOf(
                futures.toArray(new CompletableFuture[0])
        ).join();
    }


    static void main() throws InterruptedException, ExecutionException {
        List<Integer> list = List.of(1,2,3,4,5);
        new Executor_Service().chainOfOperations(list);
    }

    private static String fetchEmp(int id){ return "Empl:"+id;}
    private static String fetchTaxRate(String emp){ return "TaxRate:30%"+emp;}
    private static String calculate(String tax){ return "Tax:50%"+tax;}
    private static void sendEmail(String taxrate){
        System.out.println("Send email"+taxrate);
    }
}
