package com.sh20fk.triadamira.npc

import com.sh20fk.triadamira.client.camera.DialogueCamera
import com.sh20fk.triadamira.client.hud.DialogueHudRenderer
import com.sh20fk.triadamira.engine.Dialogue
import net.minecraft.entity.EntityType
import net.minecraft.entity.ai.goal.EscapeDangerGoal
import net.minecraft.entity.ai.goal.LookAroundGoal
import net.minecraft.entity.ai.goal.LookAtEntityGoal
import net.minecraft.entity.ai.goal.SwimGoal
import net.minecraft.entity.ai.goal.WanderAroundFarGoal
import net.minecraft.entity.data.DataTracker
import net.minecraft.entity.data.TrackedData
import net.minecraft.entity.data.TrackedDataHandlerRegistry
import net.minecraft.entity.passive.PassiveEntity
import net.minecraft.entity.player.PlayerEntity
import net.minecraft.server.world.ServerWorld
import net.minecraft.util.ActionResult
import net.minecraft.util.Hand
import net.minecraft.world.World
import software.bernie.geckolib.animatable.GeoEntity
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache
import software.bernie.geckolib.core.animation.AnimatableManager
import software.bernie.geckolib.core.animation.AnimationController
import software.bernie.geckolib.core.animation.RawAnimation
import software.bernie.geckolib.util.GeckoLibUtil

abstract class StoryNPC(entityType: EntityType<out PassiveEntity>, world: World) :
    PassiveEntity(entityType, world), GeoEntity {

    private val cache: AnimatableInstanceCache = GeckoLibUtil.createInstanceCache(this)

    companion object {
        // Два канала данных: 1. Тело (действия), 2. Лицо (эмоции)
        val SKIN_NAME: TrackedData<String> =
            DataTracker.registerData(StoryNPC::class.java, TrackedDataHandlerRegistry.STRING)
        val BODY_ANIM: TrackedData<String> =
            DataTracker.registerData(StoryNPC::class.java, TrackedDataHandlerRegistry.STRING)
        val FACE_ANIM: TrackedData<String> =
            DataTracker.registerData(StoryNPC::class.java, TrackedDataHandlerRegistry.STRING)
    }

    override fun initDataTracker() {
        super.initDataTracker()
        dataTracker.startTracking(SKIN_NAME, "elza")
        dataTracker.startTracking(BODY_ANIM, "")
        dataTracker.startTracking(FACE_ANIM, "")
    }

    override fun registerControllers(controllers: AnimatableManager.ControllerRegistrar) {
        // === 1. КОНТРОЛЛЕР ТЕЛА (Движение и действия) ===
        controllers.add(AnimationController(this, "body_controller", 5) { event ->
            val forcedAnim = dataTracker.get(BODY_ANIM)

            if (forcedAnim.isNotEmpty()) {
                return@AnimationController event.setAndContinue(RawAnimation.begin().thenLoop(forcedAnim))
            }

            if (event.isMoving) {
                if (isSneaking) {
                    return@AnimationController event.setAndContinue(
                        RawAnimation.begin().thenLoop(AnimationKeys.SNEAK_WALK)
                    )
                }
                if (isSprinting) {
                    return@AnimationController event.setAndContinue(
                        RawAnimation.begin().thenLoop(AnimationKeys.RUN)
                    )
                }
                return@AnimationController event.setAndContinue(
                    RawAnimation.begin().thenLoop(AnimationKeys.WALK)
                )
            }

            if (isSneaking) {
                return@AnimationController event.setAndContinue(
                    RawAnimation.begin().thenLoop(AnimationKeys.SNEAK)
                )
            }

            return@AnimationController event.setAndContinue(RawAnimation.begin().thenLoop(AnimationKeys.IDLE))
        })

        // === 2. КОНТРОЛЛЕР ЛИЦА (Эмоции) ===
        controllers.add(AnimationController(this, "face_controller", 2) { event ->
            val faceAnim = dataTracker.get(FACE_ANIM)

            if (faceAnim.isNotEmpty()) {
                return@AnimationController event.setAndContinue(RawAnimation.begin().thenLoop(faceAnim))
            }

            return@AnimationController event.setAndContinue(RawAnimation.begin().thenLoop("face-serious"))
        })
    }

    override fun getAnimatableInstanceCache() = cache

    override fun initGoals() {
        goalSelector.add(0, SwimGoal(this))
        goalSelector.add(1, EscapeDangerGoal(this, 1.25))
        goalSelector.add(5, WanderAroundFarGoal(this, 0.8))
        goalSelector.add(6, LookAtEntityGoal(this, PlayerEntity::class.java, 8.0f))
        goalSelector.add(7, LookAroundGoal(this))
    }

    override fun createChild(world: ServerWorld, entity: PassiveEntity): PassiveEntity? = null

    override fun interactMob(player: PlayerEntity, hand: Hand): ActionResult {
        if (hand != Hand.MAIN_HAND) return ActionResult.PASS

        if (world.isClient) {
            DialogueCamera.startDialogue(this, player)
            DialogueHudRenderer.showDialogue(getCurrentDialogue())
        }

        return ActionResult.SUCCESS
    }

    abstract fun getCurrentDialogue(): Dialogue

    var skinName: String
        get() = dataTracker.get(SKIN_NAME)
        set(value) = dataTracker.set(SKIN_NAME, value)

    // === API ДЛЯ ДИАЛОГОВ ===
    fun setBodyAnim(anim: String) {
        dataTracker.set(BODY_ANIM, anim)
    }

    fun setFaceAnim(anim: String) {
        dataTracker.set(FACE_ANIM, anim)
    }

    fun resetAnims() {
        dataTracker.set(BODY_ANIM, "")
        dataTracker.set(FACE_ANIM, "")
    }
}
