package com.example.joinannounce;

import java.nio.file.*;
import java.util.*;
import java.util.concurrent.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;

class AgreementStoreTest {
    @TempDir Path temp;
    @Test void restartKeepsConsentButChangedRevisionRequiresConsentAgain() throws Exception {
        UUID id=UUID.randomUUID();
        try(var s=new AgreementStore(temp)) {
            assertFalse(s.contains(id,"1"));s.save(id,"1").get(5,TimeUnit.SECONDS);
            assertTrue(s.contains(id,"1"));assertFalse(s.contains(id,"2"));
        }
        try(var s=new AgreementStore(temp)) {
            assertTrue(s.contains(id,"1"));s.save(id,"2").get(5,TimeUnit.SECONDS);
        }
        try(var s=new AgreementStore(temp)) {assertTrue(s.contains(id,"2"));assertFalse(s.contains(id,"1"));}
    }
    @Test void concurrentPlayersDoNotOverwriteEachOtherAndNoTemporaryFilesRemain() throws Exception {
        var ids=new ArrayList<UUID>();var futures=new ArrayList<CompletableFuture<Void>>();
        try(var s=new AgreementStore(temp)) {
            for(int i=0;i<100;i++){UUID id=UUID.randomUUID();ids.add(id);futures.add(s.save(id,"rules-1"));}
            CompletableFuture.allOf(futures.toArray(CompletableFuture[]::new)).get(10,TimeUnit.SECONDS);
        }
        try(var s=new AgreementStore(temp)){for(UUID id:ids)assertTrue(s.contains(id,"rules-1"));}
        try(var files=Files.list(temp)){assertEquals(100,files.count());}
    }
    @Test void diskFailureDoesNotPretendPlayerHasAgreed() throws Exception {
        Path dir=temp.resolve("records");UUID id=UUID.randomUUID();
        try(var s=new AgreementStore(dir)){
            Files.delete(dir);Files.writeString(dir,"blocked");
            assertThrows(ExecutionException.class,()->s.save(id,"1").get(5,TimeUnit.SECONDS));
            assertFalse(s.contains(id,"1"));
        }
    }
    @Test void closedStoreRejectsNewWrites() throws Exception {
        var s=new AgreementStore(temp);s.close();UUID id=UUID.randomUUID();
        assertThrows(ExecutionException.class,()->s.save(id,"1").get(5,TimeUnit.SECONDS));
        assertFalse(s.contains(id,"1"));
    }
}
