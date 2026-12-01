-- Active: 1795389414140@@127.0.0.1@5432@fitcontrol
CREATE TABLE aluno (
    cod_aluno INT PRIMARY KEY,
    nome_aluno VARCHAR(100) NOT NULL,
    cpf_aluno VARCHAR (14) UNIQUE,
    dt_nasc_aluno DATE NOT NULL,
    tel_aluno VARCHAR (20) NOT NULL,
    email_aluno VARCHAR (100) NOT NULL
);

CREATE TABLE professor (
    cod_professor INT PRIMARY KEY,
    nome_professor VARCHAR (100) NOT NULL,
    cpf_professor VARCHAR (14) UNIQUE,
    tel_professor VARCHAR (20) NOT NULL
);


CREATE TABLE plano(
    cod_plano INT PRIMARY KEY,
    nome_plano VARCHAR(100) NOT NULL,
    valor_plano DECIMAL(10,2) NOT NULL,
    duracao_plano INT NOT NULL
);
CREATE TABLE matricula (
    cod_matricula INT PRIMARY KEY, 
    cod_aluno INT NOT NULL,
    cod_plano INT NOT NULL,
    dt_inicio_matricula DATE NOT NULL,
    dt_fim_matricula DATE NOT NULL,
    status_matricula BOOLEAN DEFAULT (TRUE),

    CONSTRAINT fk_matricula_aluno 
        Foreign Key (cod_aluno) REFERENCES aluno (cod_aluno),        
    CONSTRAINT fk_matricula_plano 
        Foreign Key (cod_plano) REFERENCES plano (cod_plano)
);


CREATE TABLE avaliacao_fisica(
    cod_avaliacao INT PRIMARY KEY,
    cod_aluno INT NOT NULL,
    cod_professor INT NOT NULL,
    dt_avaliacao DATE NOT NULL,
    peso_avaliacao DECIMAL(5,2) NOT NULL,
    altura_avaliacao DECIMAL(5,2) NOT NULL,
    Percentual_gordura DECIMAL(5,2) NOT NULL,
    OBS_avaliacao TEXT,
    CONSTRAINT fk_avaliacao_aluno
        FOREIGN KEY (cod_aluno) REFERENCES aluno(cod_aluno),
    CONSTRAINT fk_avaliacao_professor
        FOREIGN KEY (cod_professor) REFERENCES professor(cod_professor)
);


CREATE TABLE grupo_muscular(
    cod_grupo INT PRIMARY KEY,
    nome_grupo VARCHAR(100) NOT NULL
);

CREATE TABLE exercicio(
    cod_exercicio INT PRIMARY KEY,
    nome_exercicio VARCHAR(100) NOT NULL,
    descricao_exercicio TEXT NOT NULL,
    grupo_muscular INT NOT NULL,
    
    CONSTRAINT fk_exercicio_grupo_muscular
        FOREIGN KEY (grupo_muscular) REFERENCES grupo_muscular(cod_grupo)
);


CREATE TABLE treino(
    cod_treino INT PRIMARY KEY,
    cod_professor INT NOT NULL,
    cod_aluno INT NOT NULL,
    nome_treino VARCHAR (100),
    objetivo_treino VARCHAR (50),
    dt_criacao_treino DATE NOT NULL,

    CONSTRAINT fk_treino_professor 
        Foreign Key (cod_professor) REFERENCES professor (cod_professor),
    CONSTRAINT  fk_treino_aluno 
        Foreign Key (cod_aluno) REFERENCES aluno (cod_aluno)
);

CREATE TABLE exercicio_treino(
    cod_exercicio INT NOT NULL,
    cod_treino INT NOT NULL,
    series_exercicio INT NOT NULL,
    repeticoes_exercicio INT NOT NULL,
    carga_exercicio DECIMAL(5,2) NOT NULL,
    ordem_exercicio INT NOT NULL,
    PRIMARY KEY (cod_exercicio, cod_treino),

    CONSTRAINT fk_exercicio_treino_exercicio
        FOREIGN KEY (cod_exercicio) REFERENCES exercicio(cod_exercicio),
    CONSTRAINT fk_exercicio_treino_treino
        FOREIGN KEY (cod_treino) REFERENCES treino(cod_treino)
);


create view vw_matriculas_ativas
as
 select a.nome_aluno, a.tel_aluno, p.nome_plano, p.valor_plano,
        m.dt_inicio_matricula, m.dt_fim_matricula, m.cod_matricula
 from matricula m
  inner join aluno a
   on a.cod_aluno = m.cod_aluno
  inner join plano p
   on p.cod_plano = m.cod_plano
 where m.status_matricula = true;

select * from vw_matriculas_ativas;

create function func_calcular_imc(
in pcod_avaliacao integer
)
returns decimal
language 'sql'
as $BODY$
 select round(peso_avaliacao / (altura_avaliacao * altura_avaliacao), 2) as imc
  from avaliacao_fisica
   where cod_avaliacao = pcod_avaliacao;
$BODY$;

select func_calcular_imc(1);


create procedure proc_realizar_matricula(
in pcod_matricula integer,
in pcod_aluno integer,
in pcod_plano integer
)
language 'sql'
as $BODY$
 update matricula
  set status_matricula = false
   where cod_aluno = pcod_aluno
     and status_matricula = true;

 insert into matricula (cod_matricula, cod_aluno, cod_plano,
                        dt_inicio_matricula, dt_fim_matricula, status_matricula)
 select pcod_matricula, pcod_aluno, pcod_plano,
        current_date,
        (current_date + (duracao_plano * interval '1 month'))::date,
        true
  from plano
   where cod_plano = pcod_plano;
$BODY$;

