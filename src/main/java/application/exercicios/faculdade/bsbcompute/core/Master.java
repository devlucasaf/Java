package application.exercicios.faculdade.bsbcompute.core;

import application.exercicios.faculdade.bsbcompute.config.Config;
import application.exercicios.faculdade.bsbcompute.config.RequisicaoConfig;
import application.exercicios.faculdade.bsbcompute.config.ServidorConfig;
import application.exercicios.faculdade.bsbcompute.model.EventMessage;
import application.exercicios.faculdade.bsbcompute.model.Request;
import application.exercicios.faculdade.bsbcompute.model.TaskMessage;
import application.exercicios.faculdade.bsbcompute.model.WorkerInfo;
import application.exercicios.faculdade.bsbcompute.scheduler.Scheduler;
import application.exercicios.faculdade.bsbcompute.worker.Worker;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.atomic.AtomicBoolean;

public class Master {

    public static int run(Config config, String policy) {

        BlockingQueue<EventMessage> outQueue = new LinkedBlockingQueue<>();
        AtomicBoolean stop = new AtomicBoolean(false);

        List<WorkerInfo> workers = new ArrayList<>();
        List<Thread> threads = new ArrayList<>();

        for (ServidorConfig s : config.servidores) {
            BlockingQueue<TaskMessage> q = new LinkedBlockingQueue<>();
            WorkerInfo w = new WorkerInfo(s.id, s.capacidade, q);
            workers.add(w);

            Thread thread = new Thread(new Worker(s.id, s.capacidade, q, outQueue, stop));
            threads.add(thread);
            thread.start();
        }

        List<Request> pending = new ArrayList<>();
        for (RequisicaoConfig r : config.requisicoes) {
            pending.add(new Request(r.id, r.tipo, r.prioridade, r.tempoExecucao, 0));
        }

        double start = System.nanoTime() / 1e9;

        while (!pending.isEmpty()) {

            WorkerInfo worker = Scheduler.chooseBestWorker(workers);
            if (worker == null) {
                continue;
            }

            Request request = Scheduler.pickNext(pending, policy, 0);
            pending.remove(request);

            System.out.println("Requisição " + request.id + " atribuída ao Servidor " + worker.id);

            worker.taskQueue.offer(new TaskMessage(request, start));
        }

        stop.set(true);
        return 0;
    }
}
