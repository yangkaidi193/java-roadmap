---
  type: note
  topic: java
  status: review
  tags: [并发, aqs, 锁]
  created: 2026-12-14
  source: 手写MyLock实践 / jstack死锁定位实录
---

# AQS 与手写锁

## 一句话结论

> AQS = volatile state（锁计数）+ CLH 队列（等锁排队）+ 模板方法（acquire 定骨架、tryAcquire
>   留给子类）。手写一个完全正确的锁极难——这正是 AQS 和 synchronized 存在的理由。

## 原理（自己画，不要贴别人的图）

- 核心三要素：state、CLH 等待队列、模板方法（面试口径）
  - 手写 MyLock 的三件对应物：
    - AtomicInteger 的 CAS ≈ AQS 里 Unsafe 的 compareAndSwapInt
    - LinkedBlockingQueue ≈ 简化版 CLH 队列
    - LockSupport.park/unpark ≈ AQS 的挂起唤醒
  - 我的死锁实录（jstack 定位）：
    1. 现象：main 卡在 join，无输出
    2. 排查：jstack <PID> → Thread-1 WAITING(parking) at lock:25，147秒
    3. 根因：peek 不移除 + 被唤醒线程抢锁失败再睡 + 最后一次 unpark 恰好错过 → 永久 park
  - 手写锁的三个坑：唤醒时机错过、叫醒自己（持锁者在队里）、竞态窗口

## 边界与坑

| 场景 | 会发生什么 | 怎么规避 |
|---|---|---|
| 入队晚于解锁者的 peek | 永远没人 unpark，死锁                      | 先排队再抢锁               |
| 持锁者还在队列里      | unlock 可能唤醒自己                        | 解锁前先把自己移出队       |
| park 前已有 unpark    | permit 被消耗，无事发生                    | 靠 park 的 permit 语义兜底 |
| 真实 AQS 的解法       | waitStatus 节点状态 + prev 信号 + 自旋混合 | 读源码对照（见追问） |

## 我项目里在哪用到

> 健身项目没有直接用 AQS——但 W8 会用 jstack 排查死锁，生产上排查锁问题的思路和这次完全一样。
>
> 面试口径：我手写过简化 AQS，跑出过 20000 的正确结果，也亲手制造并定位过死锁。

## 追问 3 个（自己先答，再对照笔记）

1. 真实 AQS 的 Node.waitStatus 是干什么的？解决了我踩的哪个坑？
  2. 释放锁的线程怎么精确找到下一个该被唤醒的线程？
  3. 真实 AQS 为什么先自旋几下再 park？

## 我原来以为 vs 其实

- 原来以为：锁就是 state 改个值的事。
  其实：唤醒时机、队列状态、竞态窗口——一个正确的锁要处理的问题比想象多一个数量级。
  - 原来以为：死锁只会出现在"忘记释放锁"。
    其实：park/unpark 的时序窗口就能制造死锁，而且 jstack 一抓一个准。

## 三个月后自测

>  合上笔记，能不能讲清 MyLock 死锁的三步根因，并说出真实 AQS 用 waitStatus 如何解决？能 → 标 done。
