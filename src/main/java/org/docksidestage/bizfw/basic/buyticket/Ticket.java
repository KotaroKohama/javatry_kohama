/*
 * Copyright 2019-2025 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND,
 * either express or implied. See the License for the specific language
 * governing permissions and limitations under the License.
 */
package org.docksidestage.bizfw.basic.buyticket;

import java.time.LocalTime;

/**
 * @author jflute
 * @author kohama
 */
public class Ticket {

    // ===================================================================================
    //                                                                          Definition
    //                                                                          ==========
    private static final LocalTime NIGHT_START_TIME = LocalTime.of(17, 0);

    // ===================================================================================
    //                                                                           Attribute
    //                                                                           =========
    public enum TicketType {
        ONE_DAY(1, 7400, false),
        TWO_DAY(2, 13200, false),
        FOUR_DAY(4, 22400, false),
        NIGHT_ONLY_TWO_DAY(2, 7400, true);

        private final int availableEntryDays;
        private final int price;
        private final boolean isOnlyAvailableAtNight;

        TicketType(int availableEntryDays, int price, boolean isOnlyAvailableAtNight) {
            this.availableEntryDays = availableEntryDays;
            this.price = price;
            this.isOnlyAvailableAtNight = isOnlyAvailableAtNight;
        }

        public int getAvailableEntryDays() {
            return availableEntryDays;
        }

        public int getPrice() {
            return price;
        }

        public boolean isOnlyAvailableAtNight() {
            return isOnlyAvailableAtNight;
        }
    }

    // #1on1: いいね、remainingという言葉がわかりやすい (2026/11/27)
    // 残り日数なのか、入った日数なのかの区別が必要だが、しっかりできている。
    // Entries で入園回数というint概念を示している。
    // Days で日数ってint概念を示すのが一般的なので、そのルールでいうと悪くない。
    // Times もあるか。
    // $remainingParkEntryDaysだったら、誤解は少ないかも!?
    // yes

    private final TicketType ticketType;
    private int remainingParkEntryDays;

    // ===================================================================================
    //                                                                         Constructor
    //                                                                         ===========
    public Ticket(TicketType ticketType) {
        this.ticketType = ticketType;
        this.remainingParkEntryDays = ticketType.getAvailableEntryDays();
    }

    // ===================================================================================
    //                                                                             In Park
    //                                                                             =======
    // done kohama 修行++: 呼び出し側が現在日時を提供して、それで内部ロジックがチェックするというのは... by jflute (2026/12/11)
    // ちょっと脆弱かも。現在日時は内部で解決したいところ。
    // $そうですよね、テストしづらくて...
    // 一方で、UnitTestのしやすさ、安定度も両立したいところ。
    // #1on1: いいね、ちゃんとテスト用ということがわかるように明示している (2026/12/25)
    // 一方で、呼ばせなくする工夫をもっとと考えると...
    // e.g. forTest_doInPark()
    // (mainから呼ぶと明らかに気持ち悪いメソッドにする)
    // TODO kohama 修行#: テスト用のメソッドで露骨に引数で入られるではなく... by jflute (2026/12/25)
    // (何かしらの方法でUnitTestで入園時の時刻を入れさせる必要はあるけど...)
    // もうちょい隠してる感を出したい。(密かにこんなところから指定できるんだくらいな感じで)
    // (LastaFluteのTimeManagerやswitchCurrentDate()の例を見てみた)
    // (あと現場での現在日時の取り方のお話)
    /**
     * テストで時刻を指定して入園処理を行いたいときにのみ使う。業務では引数なしで呼び出すこと
     * @param entryTime 入園時の時刻
     * @throws IllegalStateException 残り入園日数が0以下の場合、夜間のみ利用可能で夜間以外の時刻の場合
     */
    public void doInPark(LocalTime entryTime) {
        if (!hasRemainingEntryDays()) {
            throw new IllegalStateException("This ticket has no remaining park entry days: ticketType=" + ticketType.name());
        }
        if (ticketType.isOnlyAvailableAtNight() && entryTime.isBefore(NIGHT_START_TIME)) {
            throw new IllegalStateException("This ticket is night-only and can't be entered before night: ticketType=" + ticketType.name());
        }
        remainingParkEntryDays -= 1;
    }

    /**
     * 入園処理を行う
     * @throws IllegalStateException 残り入園日数が0以下の場合、夜間のみ利用可能で夜間以外の時刻の場合
     */
    public void doInPark() {
        doInPark(LocalTime.now());
    }

    // ===================================================================================
    //                                                                            Accessor
    //                                                                            ========
    // #1on1: isAlreadyIn()を1回以上のニュアンスで見てるのか、使い切りで見てるのか？ (2026/11/27)
    // 新機能追加したときに、既存のプログラムの概念が破綻することがよくある。
    // 新機能追加だからといって油断しない。
    //public boolean isAlreadyIn() {
    //    return 
    //}

    public TicketType getTicketType() {
        return ticketType;
    }

    public int getPrice() {
        return ticketType.getPrice();
    }

    public int getRemainingParkEntryDays() {
        return remainingParkEntryDays;
    }

    public boolean hasRemainingEntryDays() {
        return (remainingParkEntryDays > 0);
    }
}
