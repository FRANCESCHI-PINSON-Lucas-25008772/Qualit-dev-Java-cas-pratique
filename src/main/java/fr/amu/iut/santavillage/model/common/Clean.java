package fr.amu.iut.santavillage.model.common;


public enum Clean {
    MAUVAIS,
    CORRECT,
    BON;

    public Clean getDirty(){
        switch (this){
            case BON : return CORRECT;
            case CORRECT: return MAUVAIS;
            default: return MAUVAIS;
        }
    }
}