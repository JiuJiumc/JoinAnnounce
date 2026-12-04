package com.example.joinannounce;

import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.UUID;
import java.util.concurrent.*;

/** 仅保存 UUID 和修订号；磁盘写入由独立有界单线程完成，失败不放行。 */
final class AgreementStore implements AutoCloseable {
    private final Path directory;
    private final ConcurrentMap<UUID,String> accepted = new ConcurrentHashMap<>();
    private final ExecutorService writer = new ThreadPoolExecutor(1,1,0L,TimeUnit.MILLISECONDS,
        new ArrayBlockingQueue<>(256), r -> {var t=new Thread(r,"JiuJiuDialog-agreement-save");t.setDaemon(true);return t;},
        new ThreadPoolExecutor.AbortPolicy());
    AgreementStore(Path directory) throws java.io.IOException {
        this.directory=directory;
        Files.createDirectories(directory);
        try(var files=Files.list(directory)) {
            for(Path p:files.filter(f->f.getFileName().toString().endsWith(".txt")).toList()) {
                String name=p.getFileName().toString();
                try {accepted.put(UUID.fromString(name.substring(0,name.length()-4)),Files.readString(p,StandardCharsets.UTF_8).strip());}
                catch(IllegalArgumentException ignored) { /* 不是玩家记录，不动原文件 */ }
            }
        }
    }
    boolean contains(UUID id,String revision) {return revision.equals(accepted.get(id));}
    CompletableFuture<Void> save(UUID id,String revision) {
        try {
            return CompletableFuture.runAsync(()-> {
                Path tmp=null;
                try {
                    tmp=Files.createTempFile(directory,id.toString(),".tmp");
                    Files.writeString(tmp,revision,StandardCharsets.UTF_8);
                    try { Files.move(tmp,directory.resolve(id+".txt"),StandardCopyOption.ATOMIC_MOVE,StandardCopyOption.REPLACE_EXISTING); }
                    catch(AtomicMoveNotSupportedException e) { Files.move(tmp,directory.resolve(id+".txt"),StandardCopyOption.REPLACE_EXISTING); }
                    accepted.put(id,revision);
                } catch(java.io.IOException e) {throw new CompletionException(e);}
                finally {if(tmp!=null) try{Files.deleteIfExists(tmp);}catch(java.io.IOException ignored){}}
            },writer);
        } catch(RejectedExecutionException e) {return CompletableFuture.failedFuture(e);}
    }
    // 停用后不接受新任务；已接收的纯磁盘写入完成，不访问玩家或服务端对象。
    public void close() {writer.shutdown();}
}
