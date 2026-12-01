
insert into aluno (cod_aluno, nome_aluno, cpf_aluno, dt_nasc_aluno, tel_aluno, email_aluno) values
 (1, 'Ana Souza',        '111.111.111-11', '1998-04-12', '(71) 99111-1111', 'ana@email.com'),
 (2, 'Bruno Lima',       '222.222.222-22', '1995-09-30', '(71) 99222-2222', 'bruno@email.com'),
 (3, 'Carla Mendes',     '333.333.333-33', '2001-01-05', '(71) 99333-3333', 'carla@email.com'),
 (4, 'Diego Santos',     '444.444.444-44', '1990-07-18', '(71) 99444-4444', 'diego@email.com'),
 (5, 'Elaine Rocha',     '555.555.555-55', '1987-11-22', '(71) 99555-5555', 'elaine@email.com'),
 (6, 'Fabio Oliveira',   '666.666.666-66', '2003-03-14', '(71) 99666-6666', 'fabio@email.com'),
 (7, 'Gabriela Costa',   '777.777.777-77', '1999-12-01', '(71) 99777-7777', 'gabriela@email.com'),
 (8, 'Henrique Alves',   '888.888.888-88', '1993-06-25', '(71) 99888-8888', 'henrique@email.com');

insert into professor (cod_professor, nome_professor, cpf_professor, tel_professor) values
 (1, 'Marcos Pereira',   '901.111.111-01', '(71) 98111-0001'),
 (2, 'Juliana Ribeiro',  '902.222.222-02', '(71) 98222-0002'),
 (3, 'Rafael Nunes',     '903.333.333-03', '(71) 98333-0003'),
 (4, 'Patricia Gomes',   '904.444.444-04', '(71) 98444-0004');

insert into plano (cod_plano, nome_plano, valor_plano, duracao_plano) values
 (1, 'Mensal',      99.90,  1),
 (2, 'Trimestral', 269.90,  3),
 (3, 'Semestral',  499.90,  6),
 (4, 'Anual',      899.90, 12);

insert into matricula (cod_matricula, cod_aluno, cod_plano, dt_inicio_matricula, dt_fim_matricula, status_matricula) values
 (1, 1, 1, '2026-05-01', '2026-06-01', false),
 (2, 1, 2, '2026-10-01', '2027-01-01', true),
 (3, 2, 4, '2026-03-01', '2027-03-01', true),
 (4, 3, 2, '2026-09-15', '2026-12-15', true),
 (5, 4, 3, '2026-07-01', '2027-01-01', true),
 (6, 5, 2, '2026-11-01', '2027-02-01', true),
 (7, 6, 1, '2026-04-10', '2026-05-10', false),
 (8, 7, 4, '2026-01-15', '2027-01-15', true),
 (9, 8, 1, '2026-11-05', '2026-12-05', true);

insert into avaliacao_fisica (cod_avaliacao, cod_aluno, cod_professor, dt_avaliacao, peso_avaliacao, altura_avaliacao, percentual_gordura, obs_avaliacao) values
 (1, 1, 1, '2026-10-02', 62.50, 1.65, 24.00, 'Início do plano trimestral'),
 (2, 2, 2, '2026-03-02', 88.00, 1.80, 22.50, null),
 (3, 3, 1, '2026-09-16', 55.00, 1.60, 21.00, null),
 (4, 4, 3, '2026-07-02', 95.30, 1.75, 28.00, 'Foco em emagrecimento'),
 (5, 5, 2, '2026-11-02', 70.20, 1.68, 27.50, null),
 (6, 7, 4, '2026-01-16', 58.40, 1.62, 23.00, null),
 (7, 8, 1, '2026-11-06', 80.00, 1.78, 18.50, 'Já treinava antes'),
 (8, 2, 2, '2026-09-01', 84.50, 1.80, 20.00, 'Reavaliação: perdeu 3,5 kg');

insert into grupo_muscular (cod_grupo, nome_grupo) values
 (1, 'Peito'),
 (2, 'Costas'),
 (3, 'Pernas'),
 (4, 'Ombros'),
 (5, 'Bíceps'),
 (6, 'Tríceps'),
 (7, 'Abdômen');

insert into exercicio (cod_exercicio, nome_exercicio, descricao_exercicio, grupo_muscular) values
 ( 1, 'Supino reto',          'Empurrar a barra deitado no banco reto',         1),
 ( 2, 'Crucifixo',            'Abrir e fechar os braços com halteres no banco', 1),
 ( 3, 'Puxada frontal',       'Puxar a barra até o peito na polia alta',        2),
 ( 4, 'Remada curvada',       'Puxar a barra em direção ao abdômen, inclinado', 2),
 ( 5, 'Agachamento livre',    'Agachar com a barra apoiada nas costas',         3),
 ( 6, 'Leg press',            'Empurrar a plataforma com as pernas',            3),
 ( 7, 'Cadeira extensora',    'Estender os joelhos sentado na máquina',         3),
 ( 8, 'Desenvolvimento',      'Empurrar halteres acima da cabeça',              4),
 ( 9, 'Elevação lateral',     'Elevar halteres lateralmente até o ombro',       4),
 (10, 'Rosca direta',         'Flexionar os cotovelos com a barra',             5),
 (11, 'Tríceps pulley',       'Estender os cotovelos na polia alta',            6),
 (12, 'Abdominal supra',      'Flexionar o tronco deitado no colchonete',       7);

insert into treino (cod_treino, cod_professor, cod_aluno, nome_treino, objetivo_treino, dt_criacao_treino) values
 (1, 1, 1, 'Treino A - Superiores', 'Hipertrofia',   '2026-10-03'),
 (2, 1, 1, 'Treino B - Inferiores', 'Hipertrofia',   '2026-10-03'),
 (3, 1, 3, 'Treino Full Body',      'Condicionamento','2026-09-17'),
 (4, 2, 2, 'Treino A - Peito/Tríceps','Hipertrofia', '2026-03-03'),
 (5, 2, 2, 'Treino B - Costas/Bíceps','Hipertrofia', '2026-03-03'),
 (6, 2, 5, 'Treino Iniciante',      'Adaptação',     '2026-11-03'),
 (7, 3, 4, 'Treino Emagrecimento',  'Emagrecimento', '2026-07-03'),
 (8, 4, 7, 'Treino Pernas',         'Hipertrofia',   '2026-01-17'),
 (9, 1, 8, 'Treino Força',          'Força',         '2026-11-07');

insert into exercicio_treino (cod_exercicio, cod_treino, series_exercicio, repeticoes_exercicio, carga_exercicio, ordem_exercicio) values
 ( 1, 1, 4, 10, 30.00, 1),
 ( 3, 1, 4, 10, 35.00, 2),
 ( 8, 1, 3, 12, 10.00, 3),
 ( 5, 2, 4,  8, 40.00, 1),
 ( 6, 2, 4, 10, 120.00, 2),
 ( 7, 2, 3, 12, 30.00, 3),
 ( 5, 3, 3, 12, 20.00, 1),
 ( 3, 3, 3, 12, 25.00, 2),
 (12, 3, 3, 20,  0.00, 3),
 ( 1, 4, 4,  8, 70.00, 1),
 ( 2, 4, 3, 12, 16.00, 2),
 (11, 4, 3, 12, 25.00, 3),
 ( 3, 5, 4, 10, 60.00, 1),
 ( 4, 5, 4, 10, 50.00, 2),
 (10, 5, 3, 12, 25.00, 3),
 ( 6, 6, 3, 15, 60.00, 1),
 ( 9, 6, 3, 15,  4.00, 2),
 ( 6, 7, 4, 15, 100.00, 1),
 (12, 7, 4, 25,  0.00, 2),
 ( 5, 8, 4, 10, 35.00, 1),
 ( 7, 8, 3, 12, 25.00, 2),
 ( 5, 9, 5,  5, 100.00, 1),
 ( 1, 9, 5,  5, 80.00, 2);

select * from vw_matriculas_ativas;

select func_calcular_imc(1);
select func_calcular_imc(4);

call proc_realizar_matricula(10, 3, 4);

select * from matricula where cod_aluno = 3;

update plano
 set valor_plano = round(valor_plano * 1.10, 2)
  where cod_plano = 1;

update aluno
 set tel_aluno = '(71) 99000-1234'
  where cod_aluno = 2;

update exercicio_treino
 set carga_exercicio = carga_exercicio + 5
  where cod_treino = 1
    and cod_exercicio = 1;

delete from exercicio_treino
 where cod_treino = 6
   and cod_exercicio = 9;

insert into aluno (cod_aluno, nome_aluno, cpf_aluno, dt_nasc_aluno, tel_aluno, email_aluno)
 values (99, 'Aluno Teste', '999.999.999-99', '2000-01-01', '(71) 90000-0000', 'teste@email.com');

delete from aluno
 where cod_aluno = 99;

select a.nome_aluno, a.cpf_aluno, p.nome_plano, p.valor_plano, m.status_matricula
 from matricula m
  inner join aluno a
   on a.cod_aluno = m.cod_aluno
  inner join plano p
   on p.cod_plano = m.cod_plano
 order by a.nome_aluno;

select a.nome_aluno, t.nome_treino, et.ordem_exercicio, e.nome_exercicio,
       et.series_exercicio, et.repeticoes_exercicio, et.carga_exercicio,
       p.nome_professor, t.dt_criacao_treino
 from exercicio_treino et
  inner join exercicio e
   on e.cod_exercicio = et.cod_exercicio
  inner join treino t
   on t.cod_treino = et.cod_treino
  inner join professor p
   on p.cod_professor = t.cod_professor
  inner join aluno a
   on a.cod_aluno = t.cod_aluno
 order by a.nome_aluno, t.nome_treino, et.ordem_exercicio;

select a.nome_aluno, p.nome_professor, av.dt_avaliacao,
       av.peso_avaliacao, av.altura_avaliacao, av.percentual_gordura,
       func_calcular_imc(av.cod_avaliacao) as imc
 from avaliacao_fisica av
  inner join aluno a
   on a.cod_aluno = av.cod_aluno
  inner join professor p
   on p.cod_professor = av.cod_professor
 order by imc desc;

select p.nome_plano,
       count(m.cod_matricula) as qtd_alunos_ativos,
       sum(p.valor_plano)     as receita_total
 from plano p
  inner join matricula m
   on m.cod_plano = p.cod_plano
 where m.status_matricula = true
 group by p.cod_plano, p.nome_plano
 having count(m.cod_matricula) >= 2
 order by qtd_alunos_ativos desc;

select pr.nome_professor,
       count(t.cod_treino) as qtd_treinos
 from professor pr
  inner join treino t
   on t.cod_professor = pr.cod_professor
 group by pr.cod_professor, pr.nome_professor
 having count(t.cod_treino) >= 3
 order by qtd_treinos desc;

select g.nome_grupo,
       count(*)                          as qtd_vezes_nos_treinos,
       round(avg(et.carga_exercicio), 2) as carga_media
 from exercicio_treino et
  inner join exercicio e
   on e.cod_exercicio = et.cod_exercicio
  inner join grupo_muscular g
   on g.cod_grupo = e.grupo_muscular
 group by g.cod_grupo, g.nome_grupo
 having count(*) >= 3
 order by qtd_vezes_nos_treinos desc, carga_media desc;
