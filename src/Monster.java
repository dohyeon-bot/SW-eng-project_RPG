public class Monster extends GameCharacter {
    public Monster(int stage) {
        super(nameOf(fixStage(stage)), maxHpOf(fixStage(stage)), attackOf(fixStage(stage)));
        setSkills(skillsOf(fixStage(stage)));
    }

    public Monster(String name, int maxHp, int attack, Skill[] skills) {
        super(name, maxHp, attack);
        setSkills(skills);
    }

    private static int fixStage(int stage) {
        if (stage < 1) {
            return 1;
        }
        if (stage > 5) {
            return 5;
        }
        return stage;
    }

    private static String nameOf(int stage) {
        if (stage == 1) {
            return "슬라임";
        } else if (stage == 2) {
            return "고블린";
        } else if (stage == 3) {
            return "오크";
        } else if (stage == 4) {
            return "스켈레톤";
        }
        return "드래곤";
    }

    private static int maxHpOf(int stage) {
        if (stage == 1) {
            return 150;
        } else if (stage == 2) {
            return 220;
        } else if (stage == 3) {
            return 300;
        } else if (stage == 4) {
            return 340;
        }
        return 480;
    }

    private static int attackOf(int stage) {
        if (stage == 1) {
            return 12;
        } else if (stage == 2) {
            return 17;
        } else if (stage == 3) {
            return 22;
        } else if (stage == 4) {
            return 26;
        }
        return 20;
    }

    private static Skill[] skillsOf(int stage) {
        if (stage == 3) {
            return new Skill[] {
                new DamageSkill("Smash", TargetType.ENEMY, 3, 150)
            };
        } else if (stage == 5) {
            return new Skill[] {
                new DamageSkill("Death wing", TargetType.ENEMY, 7, 500),
                new DamageSkill("Breath", TargetType.ENEMY, 3, 300)
            };
        }
        return new Skill[0];
    }

    @Override
    public void connectBattle(GameCharacter[] party, Monster monster) {
        bindSkills(new GameCharacter[] { this }, party);
    }

    public void setTarget(GameCharacter target) {
        if (target == null) {
            return;
        }
        bindSkills(new GameCharacter[] { this }, new GameCharacter[] { target });
    }

    public Skill selectSkill() {
        Skill[] list = getSkills();

        int usableCount = 0;
        for (int i = 0; i < list.length; i++) {
            if (list[i] != null && list[i].canUse(TargetType.AUTO)) {
                usableCount++;
            }
        }
        if (usableCount == 0) {
            return null;
        }

        int pick = (int) (Math.random() * usableCount);
        for (int i = 0; i < list.length; i++) {
            if (list[i] != null && list[i].canUse(TargetType.AUTO)) {
                if (pick == 0) {
                    return list[i];
                }
                pick--;
            }
        }
        return null;
    }
}
