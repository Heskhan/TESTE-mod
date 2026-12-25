# Textos dos sistemas novos: chave -> (portugues, ingles). Usado por gen_weapons.py.
T = {
 'key.vharok.book':('Livro do personagem','Character book'),
 'vharok.book.title':('Livro de Vharok','Book of Vharok'),
 'vharok.book.stats':('Nível %s  |  XP %s/%s  |  Mana %s','Level %s  |  XP %s/%s  |  Mana %s'),
 'vharok.book.points':('Pontos de habilidade: %s','Skill points: %s'),
 'vharok.book.bonus':('Vigor: vida | Força: dano | Agilidade: velocidade | Arcano: mana e magia','Vigor: health | Might: damage | Agility: speed | Arcane: mana and magic'),
 'vharok.levelup':('Você subiu para o nível %s! Aperte K para usar o ponto.','You reached level %s! Press K to spend the point.'),
 'vharok.spell.selected':('Magia: %s (%s de mana)','Spell: %s (%s mana)'),
 'vharok.spell.nomana':('Mana insuficiente (%s de %s)','Not enough mana (%s of %s)'),
 'vharok.spell.cast':('%s  |  Mana %s/%s','%s  |  Mana %s/%s'),
 'vharok.npc.named':('%s, %s','%s, %s'),
 'vharok.site.reino':('o reino de','the kingdom of'),
 'vharok.site.cidade':('a cidade de','the town of'),
 'vharok.site.taverna':('a taverna de','the tavern of'),
 'vharok.site.found':('Você encontrou %s %s.','You found %s %s.'),
 'vharok.site.list':('%s %s — x %s, z %s (%s blocos)','%s %s — x %s, z %s (%s blocks)'),
 'vharok.quest.new':('Novo objetivo: %s','New objective: %s'),
 'vharok.quest.progress':('Progresso: %s/%s','Progress: %s/%s'),
 'vharok.quest.travel':('Arauto: "Leve a notícia a outro povoado. Use /vharok reinos para achar um."','Herald: "Take the news to another settlement. Use /vharok reinos to find one."'),
 'vharok.quest.boss_near':('Ele ainda está por perto. Termine o que começou.','It is still nearby. Finish what you started.'),
 'vharok.quest.boss_down':('O chefe caiu. Volte a um Arauto.','The boss has fallen. Return to a Herald.'),
 'vharok.quest.choose':('Arauto: "O coração está inteiro. Aperte J e escolha o destino de Vharok."','Herald: "The heart is whole. Press J and choose Vharok\'s fate."'),
 'vharok.quest.done':('Arauto: "As cinzas mudaram por sua causa. O povo vai lembrar."','Herald: "The ash has changed because of you. The people will remember."'),
 'vharok.bounty.start':('Guarda: "Há um contrato: abata %s monstros."','Guard: "There is a contract: slay %s monsters."'),
 'vharok.bounty.progress':('Guarda: "Contrato: %s/%s."','Guard: "Contract: %s/%s."'),
 'vharok.bounty.done':('Guarda: "Serviço feito. Aqui está o pagamento."','Guard: "Job done. Here is your pay."'),
 'vharok.choice.reacender':('Reacender','Rekindle'),
 'vharok.choice.matar':('Matar de vez','End him'),
 'vharok.choice.tomar':('Tomar o lugar','Take his place'),
 'vharok.ending.reacender':('Você devolve o fogo a Vharok. As cinzas param de cair, mas agora os reinos têm um deus acordado, e ele lembra quem o traiu.','You give Vharok back his fire. The ash stops falling, but now the kingdoms have a waking god, and he remembers who betrayed him.'),
 'vharok.ending.matar':('Você apaga a última brasa. Os mortos se calam. Sem deus e sem cinza, os reinos terão de responder pelos próprios pecados.','You put out the last ember. The dead fall silent. With no god and no ash, the kingdoms must answer for their own sins.'),
 'vharok.ending.tomar':('Você come o coração. A cinza agora obedece a você, e em alguma taverna alguém já planeja a sua morte.','You eat the heart. The ash now obeys you, and in some tavern someone is already planning your death.'),
}
for k,pt,en in [('vigor','Vigor','Vigor'),('forca','Força','Might'),('agilidade','Agilidade','Agility'),('arcano','Arcano','Arcane')]:
    for i,r in enumerate(['I','II','III'],1): T[f'vharok.skill.{k}{i}']=(f'{pt} {r}',f'{en} {r}')
T['vharok.skill.mestre']=('Lenda Viva','Living Legend')
for k,pt,en in [('arauto','Arauto','Herald'),('guarda','Guarda','Guard'),('ferreiro','Ferreiro','Blacksmith'),('armeiro','Armeiro','Armorer'),('taverneiro','Taverneiro','Innkeeper'),('sacerdote','Sacerdote','Priest'),('escriba','Escriba','Scribe'),('fazendeiro','Fazendeiro','Farmer'),('cacador','Caçador','Hunter'),('pescador','Pescador','Fisher')]:
    T[f'vharok.job.{k}']=(pt,en)
for k,pt,en in [('missil_arcano','Míssil Arcano','Arcane Missile'),('bola_de_fogo','Bola de Fogo','Fireball'),('passo_nebuloso','Passo Nebuloso','Misty Step'),('raio_de_fogo','Raio de Fogo','Fire Bolt'),('onda_trovejante','Onda Trovejante','Thunderwave'),('relampago','Relâmpago','Lightning'),('rajada_mistica','Rajada Mística','Eldritch Blast'),('passo_feerico','Passo Feérico','Fey Step'),('chama_infernal','Chama Infernal','Infernal Flame'),('sussurro_do_vazio','Sussurro do Vazio','Void Whisper'),('luz_curativa','Luz Curativa','Healing Light'),('maldicao_da_lamina','Maldição da Lâmina','Hexblade Curse'),('curar_ferimentos','Curar Ferimentos','Cure Wounds'),('chama_sagrada','Chama Sagrada','Sacred Flame'),('bencao','Bênção','Bless'),('chicote_de_espinhos','Chicote de Espinhos','Thorn Whip'),('palavra_curativa','Palavra Curativa','Healing Word'),('chamar_relampago','Chamar Relâmpago','Call Lightning'),('zombaria','Zombaria Cruel','Vicious Mockery'),('cancao_de_coragem','Canção de Coragem','Song of Courage'),('cantiga_de_sono','Cantiga de Sono','Lullaby'),('golpe_divino','Golpe Divino','Divine Smite'),('imposicao_de_maos','Imposição de Mãos','Lay on Hands'),('marca_do_cacador','Marca do Caçador',"Hunter's Mark"),('passo_do_vento','Passo do Vento','Wind Step')]:
    T[f'vharok.spell.{k}']=(pt,en)
Q = [  # objetivo (pt,en), fala do Arauto ao concluir (pt,en)
 ('Ato 1: procure um Arauto.','Act 1: find a Herald.','Arauto: "O rei não aparece há quarenta noites, e os mortos repetem um nome. Faça-os calar."','Herald: "The king has not been seen for forty nights, and the dead repeat a name. Silence them."'),
 ('Destrua 8 mortos-vivos e volte a um Arauto.','Destroy 8 undead and return to a Herald.','Arauto: "Eles diziam Vharok, não é? Então é verdade: as cinzas estão acordando."','Herald: "They said Vharok, didn\'t they? Then it is true: the ash is waking."'),
 ('Fale de novo com o Arauto.','Speak with the Herald again.','Arauto: "O castelo mente. Procure quem guarda os registros em outro povoado."','Herald: "The castle lies. Seek the keeper of records in another settlement."'),
 ('Vá a outro povoado e fale com o Arauto.','Go to another settlement and talk to its Herald.','Arauto: "O rei vive sob o castelo, respirando cinza. O Cavaleiro dele caça quem sabe disso. Agora você sabe."','Herald: "The king lives below the castle, breathing ash. His Knight hunts those who know. Now you know."'),
 ('Enfrente o Cavaleiro de Cinzas (fale com um Arauto para atraí-lo).','Face the Ash Knight (talk to a Herald to lure him).','Arauto: "Dentro da armadura só havia cinza e o brasão do primeiro rei."','Herald: "Inside the armor there was only ash and the first king\'s crest."'),
 ('Ato 2: destrua 15 mortos-vivos.','Act 2: destroy 15 undead.','Arauto: "Os saurinos entendem o que os mortos cantam: cada reino guarda um pedaço do coração do deus."','Herald: "The saurians understand what the dead sing: each kingdom holds a piece of the god\'s heart."'),
 ('Leve o fragmento a outro povoado.','Carry the shard to another settlement.','Arauto: "O último pedaço tem um guardião que se esqueceu de morrer."','Herald: "The last piece has a guardian that forgot to die."'),
 ('Derrote o Guardião do Coração.','Defeat the Guardian of the Heart.','Arauto: "Os fundadores dos reinos mataram Vharok. Nossa paz foi comprada com um assassinato."','Herald: "The founders of the kingdoms killed Vharok. Our peace was bought with a murder."'),
 ('Ato 3: avise outro povoado do que descobriu.','Act 3: warn another settlement of what you learned.','Arauto: "Ele vem cobrar. Quando estiver pronto, chame-o."','Herald: "He comes to collect. When you are ready, call him."'),
 ('Enfrente Vharok Desperto.','Face Vharok Awakened.','Arauto: "Você está com o coração inteiro. Ninguém pode escolher por você."','Herald: "You hold the whole heart. No one can choose for you."'),
 ('Escolha o destino de Vharok (tecla J).','Choose the fate of Vharok (J key).','',''),
 ('A história terminou. Os contratos dos Guardas continuam.','The story is over. Guard contracts remain.','',''),
]
for i,(gp,ge,tp,te) in enumerate(Q):
    T[f'vharok.quest.{i}.goal']=(gp,ge); T[f'vharok.quest.{i}.talk']=(tp,te)
for n,pt,en,ap,ae in [(4,'Cavaleiro de Cinzas','Ash Knight','Uma armadura se levanta da poeira.','A suit of armor rises from the dust.'),(7,'Guardião do Coração','Guardian of the Heart','A terra se abre e o Guardião sai, faminto.','The ground opens and the Guardian crawls out, starving.'),(9,'Vharok Desperto','Vharok Awakened','O céu escurece. "Quem carrega meu coração?"','The sky darkens. "Who carries my heart?"')]:
    T[f'vharok.boss.{n}']=(pt,en); T[f'vharok.boss.{n}.appear']=(ap,ae)

T['entity.vharok.npc']=('Morador','Townsfolk')
SIDE = {
 'ferreiro':('Ferreiro','Traga %s barras de ferro ao Ferreiro.','Bring %s iron ingots to the Blacksmith.','"A forja está fria. Preciso de ferro."','"The forge is cold. I need iron."'),
 'armeiro':('Armeiro','Traga %s couros ao Armeiro.','Bring %s leather to the Armorer.','"Armadura sem couro machuca quem usa."','"Armor without leather hurts the wearer."'),
 'fazendeiro':('Fazendeiro','Traga %s trigos ao Fazendeiro.','Bring %s wheat to the Farmer.','"A cinza matou metade da colheita."','"The ash killed half the harvest."'),
 'pescador':('Pescador','Traga %s bacalhaus ao Pescador.','Bring %s cod to the Fisher.','"O rio anda dando só peixe cinzento. Ache os bons."','"The river only gives grey fish. Find the good ones."'),
 'cacador':('Caçador','Abata %s aranhas e volte ao Caçador.','Kill %s spiders and return to the Hunter.','"Há teias demais na trilha."','"Too many webs on the trail."'),
 'taverneiro':('Taverneiro','Abata %s creepers e volte ao Taverneiro.','Kill %s creepers and return to the Innkeeper.','"Um deles quase levou minha adega."','"One of them nearly took my cellar."'),
 'sacerdote':('Sacerdote','Liberte %s mortos-vivos e volte ao Sacerdote.','Free %s undead and return to the Priest.','"Eles não deviam estar de pé. Dê descanso a eles."','"They should not be standing. Grant them rest."'),
 'escriba':('Escriba','Leve a carta a um Escriba de outro povoado (%s entrega).','Take the letter to a Scribe in another settlement (%s delivery).','"Esta carta não pode cair nas mãos do castelo."','"This letter must not reach the castle."'),
}
for k,(n,gp,ge,ip,ie) in SIDE.items():
    T[f'vharok.side.{k}.goal']=(gp,ge); T[f'vharok.side.{k}.intro']=(f'{n}: {ip}',f'{n}: {ie}')
T['vharok.side.busy']=('Termine antes a missão que você já aceitou (tecla J).','Finish the task you already took first (J key).')
T['vharok.side.done']=('Missão secundária concluída!','Side quest complete!')

T.update({
 'key.vharok.journal':('Diário de missões','Quest journal'),
 'key.vharok.talk':('Falar sobre missões com o NPC','Talk to an NPC about quests'),
 'vharok.journal.title':('Diário de Missões','Quest Journal'),
 'vharok.journal.main':('História principal — Ato %s','Main story — Act %s'),
 'vharok.journal.side':('Missão secundária','Side quest'),
 'vharok.journal.noside':('Nenhuma. Olhe para um NPC e aperte G.','None. Look at an NPC and press G.'),
 'vharok.journal.bounty':('Contrato da guarda','Guard contract'),
 'vharok.journal.nobounty':('Nenhum contrato aberto.','No open contract.'),
 'vharok.bounty.count':('Monstros abatidos: %s/%s','Monsters slain: %s/%s'),
 'vharok.journal.hint':('G: aceitar ou entregar missão olhando para o NPC','G: take or hand in a quest while looking at the NPC'),
 'vharok.talk.nobody':('Olhe para um NPC bem de perto.','Look at a nearby NPC.'),
 'vharok.talk.noquest':('Esta pessoa não tem missão para você.','This person has no quest for you.'),
 'vharok.book.journal':('Diário de missões (J)','Quest journal (J)'),
 'vharok.book.look':('Aparência','Appearance'),
 'vharok.look.title':('Aparência','Appearance'),
 'vharok.look.done':('Pronto','Done'),
 'vharok.look.unavailable':('Esta raça tem aparência própria.','This race has its own appearance.'),
 'vharok.look.gender':('Gênero: %s','Gender: %s'),
 'vharok.look.gender.0':('Masculino','Male'),
 'vharok.look.gender.1':('Feminino','Female'),
 'vharok.look.hair':('Cabelo: %s','Hair: %s'),
 'vharok.look.hair.0':('Careca','Bald'),
 'vharok.look.hair.1':('Curto','Short'),
 'vharok.look.hair.2':('Longo','Long'),
 'vharok.look.hair.3':('Rabo de cavalo','Ponytail'),
 'vharok.look.hair.4':('Tranças','Braids'),
 'vharok.look.hair.5':('Moicano','Mohawk'),
 'vharok.look.hair.6':('Coque','Bun'),
 'vharok.look.haircolor':('Cor do cabelo: %s','Hair color: %s'),
 'vharok.look.beard':('Barba: %s','Beard: %s'),
 'vharok.look.beard.0':('Sem','None'),
 'vharok.look.beard.1':('Por fazer','Stubble'),
 'vharok.look.beard.2':('Curta','Short'),
 'vharok.look.beard.3':('Longa','Long'),
 'vharok.look.skin':('Pele: %s','Skin: %s'),
 'vharok.look.skin.race':('da raça','race'),
 'vharok.look.eyes':('Olhos: %s','Eyes: %s'),
 'vharok.look.clothes':('Roupa: %s','Outfit: %s'),
})
T.update({
 'vharok.spell.escudo_arcano':('Escudo Arcano','Arcane Shield'),
 'vharok.spell.nova_de_gelo':('Nova de Gelo','Frost Nova'),
 'vharok.spell.chuva_de_meteoros':('Chuva de Meteoros','Meteor Swarm'),
 'vharok.spell.raizes_prendedoras':('Raízes Prendedoras','Entangling Roots'),
 'vharok.spell.forma_selvagem':('Forma Selvagem','Wild Shape'),
 'vharok.spell.alcateia':('Chamar a Alcateia','Call the Pack'),
 'vharok.spell.encanto_feerico':('Encanto Feérico','Fey Charm'),
 'vharok.spell.veu_dos_sonhos':('Véu dos Sonhos','Veil of Dreams'),
 'vharok.spell.pacto_de_sangue':('Pacto de Sangue','Blood Pact'),
 'vharok.spell.fogo_do_abismo':('Fogo do Abismo','Abyssal Fire'),
 'vharok.spell.tentaculos_do_vazio':('Tentáculos do Vazio','Void Tentacles'),
 'vharok.spell.olhar_do_alem':('Olhar do Além','Gaze from Beyond'),
 'vharok.spell.lanca_radiante':('Lança Radiante','Radiant Lance'),
 'vharok.spell.asas_de_luz':('Asas de Luz','Wings of Light'),
 'vharok.spell.lamina_espectral':('Lâmina Espectral','Spectral Blade'),
 'vharok.spell.armadura_de_sombras':('Armadura de Sombras','Armor of Shadows'),
})
